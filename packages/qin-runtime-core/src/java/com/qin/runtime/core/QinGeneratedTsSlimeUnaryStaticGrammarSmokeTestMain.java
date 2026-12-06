package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinGeneratedTsSlimeUnaryStaticGrammarSmokeTestMain {
    private QinGeneratedTsSlimeUnaryStaticGrammarSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path generatedRoot = qinRoot.resolve(".qin")
                .resolve("generated")
                .resolve("qin-parser")
                .resolve("ts-esm");
        if (!Files.isRegularFile(generatedRoot.resolve("com").resolve("slime").resolve("parser")
                .resolve("expressions").resolve("SlimeUnaryExpressionStaticGrammar.ts"))) {
            throw new IllegalStateException("Expected generated Qin parser TS at " + generatedRoot);
        }

        Path smokeRoot = Files.createTempDirectory("qin-generated-slime-unary-static-grammar-smoke-");
        Files.writeString(smokeRoot.resolve("qin.config.js"), """
                export default {
                  name: "qin-generated-slime-unary-static-grammar-smoke",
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
                // Smoke version: recompile after switch-expression static-condition lowering.
                import {
                  com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar
                } from "@qin/generated-qin-parser-ts/com/subhuti/parser/SubhutiStaticGrammar.ts";
                import {
                  com_slime_parser_expressions_SlimeUnaryExpressionStaticGrammar as SlimeUnaryExpressionStaticGrammar
                } from "@qin/generated-qin-parser-ts/com/slime/parser/expressions/SlimeUnaryExpressionStaticGrammar.ts";

                const manualGrammar = SubhutiStaticGrammar.builder()
                  .declareExternalRule("MemberExpression")
                  .declareGate("manual.notNew")
                  .rule(SubhutiStaticGrammar.rule("NewExpression", SubhutiStaticGrammar.or(
                    SubhutiStaticGrammar.alt(
                      SubhutiStaticGrammar.gate("manual.notNew"),
                      SubhutiStaticGrammar.call("MemberExpression")
                    ),
                    SubhutiStaticGrammar.alt(
                      SubhutiStaticGrammar.consume("New"),
                      SubhutiStaticGrammar.call("NewExpression")
                    )
                  )))
                  .build();
                const grammar = SlimeUnaryExpressionStaticGrammar.grammar();
                ({
                  manualHasNewExpression: manualGrammar.rule("NewExpression") !== null,
                  hasNewExpression: grammar.rule("NewExpression") !== null
                });
                """, "generated_slime_unary_static_grammar");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        require(Boolean.TRUE.equals(map.get("manualHasNewExpression")),
                "manual generated grammar exposes NewExpression: " + map);
        require(Boolean.TRUE.equals(map.get("hasNewExpression")),
                "generated Slime unary static grammar exposes NewExpression: " + map);

        System.out.println("QinGeneratedTsSlimeUnaryStaticGrammarSmokeTestMain OK " + map);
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
