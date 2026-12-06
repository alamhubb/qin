package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJsRuntimeClassMethodArgumentSmokeTestMain {
    private QinJsRuntimeClassMethodArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-runtime-class-method-argument-");
        Files.writeString(root.resolve("qin.config.js"),
                "export default { name: \"qin-js-runtime-class-method-argument\" };\n",
                StandardCharsets.UTF_8);
        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                """
                // arg-smoke-v3
                class Echo {
                  echo(value) {
                    return value;
                  }
                }
                const echo = new Echo();
                const __qinResult = echo.echo("ok");
                if (typeof globalThis !== "undefined") {
                  globalThis.__qinResult = __qinResult;
                }
                """,
                "js_runtime_class_method_argument");
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected class method argument result ok, got: " + result);
        }
        System.out.println("QinJsRuntimeClassMethodArgumentSmokeTestMain OK");
    }
}
