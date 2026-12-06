package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinGeneratedTsEnumStaticEqualitySmokeTestMain {
    private QinGeneratedTsEnumStaticEqualitySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path generatedRoot = qinRoot.resolve(".qin")
                .resolve("generated")
                .resolve("qin-parser")
                .resolve("ts-esm");
        if (!Files.isRegularFile(generatedRoot.resolve("com").resolve("subhuti").resolve("parser")
                .resolve("SubhutiStaticGrammar.ts"))) {
            throw new IllegalStateException("Expected generated Qin parser TS at " + generatedRoot);
        }

        Path smokeRoot = Files.createTempDirectory("qin-generated-ts-enum-static-equality-smoke-");
        Files.writeString(smokeRoot.resolve("qin.config.js"), """
                export default {
                  name: "qin-generated-ts-enum-static-equality-smoke",
                  type: "library",
                  entry: "main.ts",
                  packageOverrides: {
                    "@qin/generated-qin-parser-ts": "%s",
                    "@qin/java-sdk-js": "%s"
                  }
                }
                """.formatted(
                jsPath(generatedRoot),
                jsPath(generatedRoot.getParent().resolve("java-sdk-js"))),
                StandardCharsets.UTF_8);

        Object result = new QinJsPackageRunner().runModuleSource(smokeRoot, """
                import {
                  com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar,
                  com_subhuti_parser_SubhutiStaticGrammar$NodeKind as NodeKind
                } from "@qin/generated-qin-parser-ts/com/subhuti/parser/SubhutiStaticGrammar.ts";

                const consumeNode = SubhutiStaticGrammar.consume("New");
                const consumeKind = consumeNode.kind();
                const staticConsume = NodeKind.__qin_field_CONSUME;
                const recursiveAlt = SubhutiStaticGrammar.alt(
                  consumeNode,
                  SubhutiStaticGrammar.call("NewExpression")
                );
                const recursiveAltChildren = recursiveAlt.children();
                const recursiveAltMustConsume = SubhutiStaticGrammar.sequenceMustConsume(recursiveAltChildren);
                ({
                  nodeName: consumeNode.name(),
                  recursiveAltChildrenSize: recursiveAltChildren.size(),
                  kindIsNull: consumeKind === null,
                  staticIsNull: staticConsume === null,
                  strictEqual: consumeKind === staticConsume,
                  looseEqual: __qin_binary__("==", consumeKind, staticConsume),
                  recursiveAltMustConsume
                });
                """, "generated_ts_enum_static_equality");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        require("New".equals(map.get("nodeName")), "consume node name is preserved: " + map);
        require(Boolean.FALSE.equals(map.get("kindIsNull")), "consume node kind is initialized: " + map);
        require(Boolean.FALSE.equals(map.get("staticIsNull")), "static enum field is initialized: " + map);
        require(Boolean.TRUE.equals(map.get("strictEqual")),
                "generated enum static field preserves strict identity: " + map);
        require(Boolean.TRUE.equals(map.get("looseEqual")),
                "generated enum static field preserves Qin binary equality: " + map);
        require(Number.class.isInstance(map.get("recursiveAltChildrenSize"))
                        && ((Number) map.get("recursiveAltChildrenSize")).intValue() == 2,
                "recursive alt should expose two children: " + map);
        require(Boolean.TRUE.equals(map.get("recursiveAltMustConsume")),
                "static sequenceMustConsume must see consume-before-recursive-call: " + map);

        System.out.println("QinGeneratedTsEnumStaticEqualitySmokeTestMain OK " + map);
    }

    private static Path findQinRoot() {
        Path search = Path.of("").toAbsolutePath().normalize();
        while (search != null) {
            if (Files.isDirectory(search.resolve("packages").resolve("qin-runtime-core"))
                    && Files.isDirectory(search.resolve("packages").resolve("qin-parser"))
                    && Files.isRegularFile(search.resolve("qin.config.js"))) {
                return search;
            }
            search = search.getParent();
        }
        throw new IllegalStateException("Cannot find Qin repo root");
    }

    private static String jsPath(Path path) {
        return path.toAbsolutePath().normalize().toString().replace('\\', '/');
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
