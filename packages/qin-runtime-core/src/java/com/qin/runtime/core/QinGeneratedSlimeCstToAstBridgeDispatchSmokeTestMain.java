package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinGeneratedSlimeCstToAstBridgeDispatchSmokeTestMain {
    private QinGeneratedSlimeCstToAstBridgeDispatchSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path generatedRoot = args.length > 0
                ? Path.of(args[0]).toAbsolutePath().normalize()
                : qinRoot.resolve("packages").resolve("qin-language").resolve("generated")
                .resolve("qin-parser-ts");
        Path javaSdkRoot = args.length > 1
                ? Path.of(args[1]).toAbsolutePath().normalize()
                : qinRoot.resolve("packages").resolve("qin-language").resolve("generated")
                .resolve("java-sdk-js");
        require(Files.isRegularFile(generatedRoot.resolve("SlimeCstToAstBridge.ts")),
                "generated SlimeCstToAstBridge.ts");
        require(Files.isRegularFile(generatedRoot.resolve("package.json")),
                "generated Qin parser package.json");
        require(Files.isRegularFile(javaSdkRoot.resolve("package.json")),
                "generated java-sdk-js package.json");

        Path smokeRoot = Files.createTempDirectory("qin-slime-cst-to-ast-bridge-dispatch-");
        Files.writeString(smokeRoot.resolve("qin.config.js"), """
                export default {
                  name: "qin-slime-cst-to-ast-bridge-dispatch-smoke",
                  type: "library",
                  entry: "main.ts",
                  packageOverrides: {
                    "@qin/generated-qin-parser-ts": "%s",
                    "@qin/java-sdk-js": "%s"
                  }
                }
                """.formatted(jsPath(generatedRoot), jsPath(javaSdkRoot)),
                StandardCharsets.UTF_8);

        Object result = new QinJsPackageRunner().runModuleSource(smokeRoot, """
                import {
                  SlimeCstToAst,
                  SlimeCstToAstUtils,
                  registerSlimeCstToAstUtil
                } from "@qin/generated-qin-parser-ts/SlimeCstToAstBridge";
                import { com_subhuti_struct_SubhutiCst as SubhutiCst } from "@qin/generated-qin-parser-ts/SubhutiCst";
                import { com_slime_ast_nodes_expressions_Identifier as Identifier } from "@qin/generated-qin-parser-ts/com/slime/ast/nodes/expressions/Identifier";

                class CustomCstToAst extends SlimeCstToAst {
                  createPrimaryExpressionAst(cst: SubhutiCst) {
                    return new Identifier(cst.getName(), null);
                  }
                }

                const custom = new CustomCstToAst();
                registerSlimeCstToAstUtil(custom);
                const cst = SubhutiCst.builder().name("BridgeSmokePrimaryExpression").build();
                const ast = SlimeCstToAstUtils.createPrimaryExpressionAst(cst);
                ({
                  astName: ast.name(),
                  customType: typeof custom.createPrimaryExpressionAst,
                  facadeType: typeof SlimeCstToAstUtils.createPrimaryExpressionAst
                });
                """, "slime_cst_to_ast_bridge_dispatch");
        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected bridge dispatch result object, got: " + result);
        }
        require("BridgeSmokePrimaryExpression".equals(map.get("astName")),
                "SlimeCstToAstBridge forwards CST argument to registered subclass: "
                        + QinObjectJsonEncoder.toJson(result));
        System.out.println("QinGeneratedSlimeCstToAstBridgeDispatchSmokeTestMain OK");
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
            throw new IllegalStateException("Expected " + message);
        }
    }
}
