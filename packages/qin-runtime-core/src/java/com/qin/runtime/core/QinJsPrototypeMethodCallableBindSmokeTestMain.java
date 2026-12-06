package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Generated Java prototype method values must support Function.bind semantics.
 */
public final class QinJsPrototypeMethodCallableBindSmokeTestMain {
    private QinJsPrototypeMethodCallableBindSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import OvsParser from "ovs-compiler/src/parser/OvsParser.ts";

                const parser = new OvsParser("div { \\"ok\\" }");
                const cst = parser.OvsProgram();
                const boundChildren = cst.getChildren.bind(cst);
                const children = boundChildren();
                ({
                  cstName: cst.getName(),
                  childCount: children.length
                });
                """, "prototype_method_callable_bind");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        require("OvsProgram".equals(String.valueOf(map.get("cstName"))),
                "Expected OvsProgram CST, got: " + map);
        require(numberValue(map.get("childCount")) > 0,
                "Expected bound getChildren() to return children, got: " + map);

        System.out.println("QinJsPrototypeMethodCallableBindSmokeTestMain OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    private static int numberValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }
}
