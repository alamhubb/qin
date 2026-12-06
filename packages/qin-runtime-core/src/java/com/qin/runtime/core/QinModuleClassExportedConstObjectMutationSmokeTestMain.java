package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Focused smoke for an exported const object that is populated by a top-level
 * helper function before an importer reads and calls the stored member.
 */
public final class QinModuleClassExportedConstObjectMutationSmokeTestMain {
    private QinModuleClassExportedConstObjectMutationSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-exported-const-object-mutation-");
        Files.writeString(root.resolve("qin.config.js"),
                "{ \"name\": \"module-class-exported-const-object-mutation\" }\n",
                StandardCharsets.UTF_8);
        Files.writeString(root.resolve("utils.ts"), """
                export const Utils = {} as any;

                function bindForwarders(): void {
                  const utils: any = Utils;
                  utils.toFileAst = function (value: any) {
                    return "file:" + value;
                  };
                }

                bindForwarders();
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("entry.ts"), """
                import { Utils } from "./utils.ts";

                const keys = Object.keys(Utils).join(",");
                ({ keys, result: Utils.toFileAst("ok") });
                """, StandardCharsets.UTF_8);

        Object value = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                root.resolve("entry.ts"),
                root,
                "probe.QinModuleClassExportedConstObjectMutationSmoke",
                "",
                root.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + QinObjectJsonEncoder.toJson(value));
        }
        Object keys = map.get("keys");
        Object result = map.get("result");
        if (!String.valueOf(keys).contains("toFileAst") || !"file:ok".equals(result)) {
            throw new IllegalStateException("Expected exported object mutation to be visible, got: "
                    + QinObjectJsonEncoder.toJson(value));
        }
        System.out.println("QinModuleClassExportedConstObjectMutationSmokeTestMain OK");
    }
}
