package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * The runtime method bridge must resolve inherited factory methods from the
 * workspace slime-ast package with Qin array/list arguments.
 */
public final class QinModuleClassSlimeAstInheritedArrayExpressionSmokeTestMain {
    private QinModuleClassSlimeAstInheritedArrayExpressionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import { SlimeAstCreateUtils } from "slime-ast";

                const array = SlimeAstCreateUtils.createArrayExpression([]);
                const object = SlimeAstCreateUtils.createObjectExpression([]);

                ({
                  arrayType: array == null ? "" : array.type,
                  arrayLength: array == null ? -1 : array.elements.length,
                  objectType: object == null ? "" : object.type,
                  objectLength: object == null ? -1 : object.properties.length
                });
                """, "slime_ast_inherited_array_expression");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        require("ArrayExpression".equals(String.valueOf(map.get("arrayType"))),
                "Expected ArrayExpression, got: " + map);
        require(numberValue(map.get("arrayLength")) == 0,
                "Expected empty array elements, got: " + map);
        require("ObjectExpression".equals(String.valueOf(map.get("objectType"))),
                "Expected ObjectExpression, got: " + map);
        require(numberValue(map.get("objectLength")) == 0,
                "Expected empty object properties, got: " + map);

        System.out.println("QinModuleClassSlimeAstInheritedArrayExpressionSmokeTestMain OK");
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
