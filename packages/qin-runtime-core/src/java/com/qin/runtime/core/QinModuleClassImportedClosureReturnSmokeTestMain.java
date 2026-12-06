package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinModuleClassImportedClosureReturnSmokeTestMain {
    private QinModuleClassImportedClosureReturnSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-imported-closure-return-");
        Files.writeString(root.resolve("qin.config.js"), "{ \"name\": \"imported-closure-return\" }\n",
                StandardCharsets.UTF_8);
        Files.writeString(root.resolve("helper.js"), """
                export const Helper = {
                  collect(items) {
                    const values = [];
                    for (const item of items) {
                      values.push(item);
                    }
                    return {
                      code: values.join(","),
                      mapping: []
                    };
                  }
                };
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("transform.js"), """
                import { Helper } from "./helper.js";

                let logged = false;
                const VERSION = "1";

                export function transform(items) {
                  if (!logged) {
                    const marker = VERSION;
                    logged = marker === "1";
                  }
                  const result = Helper.collect(items);
                  const mapping = result.mapping.filter(
                    (m) => m.source && m.generate && m.source.length > 0
                  );
                  return {
                    code: result.code,
                    mapping,
                    hasStyles: items.length > 0
                  };
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("main.js"), """
                import { transform } from "./transform.js";

                const first = transform(["displayFlex", "colorBlue"]);
                const second = transform(["gapSm"]);
                ({
                  firstCode: first && first.code,
                  firstHasStyles: first && first.hasStyles,
                  firstMappingLength: first && first.mapping && first.mapping.length,
                  secondCode: second && second.code
                });
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                root.resolve("main.js"),
                root,
                "probe.QinModuleClassImportedClosureReturnSmoke",
                "",
                root.resolve(".qin").resolve("module-class-cache"),
                "");
        Map<?, ?> map = (Map<?, ?>) result;
        if (!"displayFlex,colorBlue".equals(map.get("firstCode"))) {
            throw new IllegalStateException("Expected first imported transform code, got: "
                    + QinObjectJsonEncoder.toJson(result));
        }
        if (!Boolean.TRUE.equals(map.get("firstHasStyles"))) {
            throw new IllegalStateException("Expected imported transform hasStyles=true, got: "
                    + QinObjectJsonEncoder.toJson(result));
        }
        if (!(map.get("firstMappingLength") instanceof Number mappingLength)
                || mappingLength.doubleValue() != 0.0d) {
            throw new IllegalStateException("Expected imported transform empty mapping, got: "
                    + QinObjectJsonEncoder.toJson(result));
        }
        if (!"gapSm".equals(map.get("secondCode"))) {
            throw new IllegalStateException("Expected second imported transform code, got: "
                    + QinObjectJsonEncoder.toJson(result));
        }

        Path duplicateRoot = Files.createTempDirectory("qin-module-class-imported-duplicate-export-");
        Files.writeString(duplicateRoot.resolve("qin.config.js"), "{ \"name\": \"duplicate-export\" }\n",
                StandardCharsets.UTF_8);
        Files.writeString(duplicateRoot.resolve("a.js"), """
                export function transform(value) {
                  return { code: "a:" + value };
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(duplicateRoot.resolve("b.js"), """
                export function transform(value) {
                  return { code: "b:" + value };
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(duplicateRoot.resolve("main.js"), """
                import { transform as transformA } from "./a.js";
                import { transform as transformB } from "./b.js";

                const a = transformA("one");
                const b = transformB("two");
                ({ aCode: a && a.code, bCode: b && b.code });
                """, StandardCharsets.UTF_8);
        Object duplicateResult = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                duplicateRoot.resolve("main.js"),
                duplicateRoot,
                "probe.QinModuleClassImportedDuplicateExportSmoke",
                "",
                duplicateRoot.resolve(".qin").resolve("module-class-cache"),
                "");
        Map<?, ?> duplicateMap = (Map<?, ?>) duplicateResult;
        if (!"a:one".equals(duplicateMap.get("aCode")) || !"b:two".equals(duplicateMap.get("bCode"))) {
            throw new IllegalStateException("Expected duplicate exported function imports to stay module-scoped, got: "
                    + QinObjectJsonEncoder.toJson(duplicateResult));
        }
        System.out.println("QinModuleClassImportedClosureReturnSmokeTestMain OK");
    }
}
