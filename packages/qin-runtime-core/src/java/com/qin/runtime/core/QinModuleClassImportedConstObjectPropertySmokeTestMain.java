package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for declaration-class methods reading a named imported const
 * object, for example {@code ImportedNames.SomeProperty}.
 */
public final class QinModuleClassImportedConstObjectPropertySmokeTestMain {
    private QinModuleClassImportedConstObjectPropertySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-imported-const-object-property-");
        Files.writeString(root.resolve("qin.config.js"), "{ \"name\": \"module-class-imported-const-object-property\" }\n",
                StandardCharsets.UTF_8);
        Files.writeString(root.resolve("names.ts"), """
                export const ImportedNames = {
                  ImportDeclaration: "ImportDeclaration"
                };
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("system.ts"), """
                import { ImportedNames } from "./names.ts";

                class UsesImportedNames {
                  create(): any {
                    return { type: ImportedNames.ImportDeclaration };
                  }
                }

                new UsesImportedNames().create();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                root.resolve("system.ts"),
                root,
                "probe.QinModuleClassImportedConstObjectPropertySmoke",
                "",
                root.resolve(".qin").resolve("module-class-cache"),
                "");
        Object type = ((java.util.Map<?, ?>) result).get("type");
        if (!"ImportDeclaration".equals(type)) {
            throw new IllegalStateException("Expected imported const object property value, got: "
                    + QinObjectJsonEncoder.toJson(result));
        }
        System.out.println("QinModuleClassImportedConstObjectPropertySmokeTestMain OK");
    }
}
