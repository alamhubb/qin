package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinJsRuntimeDeepExternalizedClassModelSmokeTestMain {
    private QinJsRuntimeDeepExternalizedClassModelSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-runtime-deep-class-model-");
        Files.writeString(
                root.resolve("qin.config.js"),
                "export default { name: \"qin-js-runtime-deep-class-model\" };\n",
                StandardCharsets.UTF_8);

        StringBuilder deepReturnExpression = new StringBuilder("1");
        for (int i = 0; i < 260; i++) {
            deepReturnExpression.append(" + 1");
        }
        StringBuilder largeArrayLiteral = new StringBuilder("[");
        for (int i = 0; i < 9_000; i++) {
            if (i > 0) {
                largeArrayLiteral.append(", ");
            }
            largeArrayLiteral.append(i);
        }
        largeArrayLiteral.append("]");

        StringBuilder source = new StringBuilder();
        source.append("/*");
        source.append("x".repeat(60_000));
        source.append("*/\n");
        source.append("""
                const methodName = "m";
                class DeepRuntimeClass {
                  [methodName]() {
                    return %s;
                  }
                  large() {
                    return %s.length;
                  }
                }
                const instance = new DeepRuntimeClass();
                ({ ok: instance != null });
                """.formatted(deepReturnExpression, largeArrayLiteral));

        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                source.toString(),
                "js_runtime_deep_externalized_class_model");
        if (!(result instanceof Map<?, ?> map) || !Boolean.TRUE.equals(map.get("ok"))) {
            throw new IllegalStateException("Expected deep externalized class model result ok=true, got: " + result);
        }
        System.out.println("QinJsRuntimeDeepExternalizedClassModelSmokeTestMain OK");
    }
}
