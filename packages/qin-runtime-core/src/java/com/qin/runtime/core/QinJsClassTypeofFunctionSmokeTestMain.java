package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves source-visible Qin/TS classes keep JavaScript class typeof semantics
 * after lowering to JVM module classes.
 */
public final class QinJsClassTypeofFunctionSmokeTestMain {
    private QinJsClassTypeofFunctionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-class-typeof-function-");
        Object result = new QinJsPackageRunner().runModuleSource(root, """
                class ExportedClass {
                  value(): string {
                    return "ok";
                  }
                }
                ({
                  type: typeof ExportedClass,
                  constructed: new ExportedClass().value()
                });
                """, "class_typeof_function");
        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected result map, got: " + result);
        }
        if (!"function".equals(map.get("type"))) {
            throw new IllegalStateException("Expected class typeof function, got: " + map.get("type"));
        }
        if (!"ok".equals(map.get("constructed"))) {
            throw new IllegalStateException("Expected constructed value ok, got: " + map.get("constructed"));
        }
        System.out.println("QinJsClassTypeofFunctionSmokeTestMain OK");
    }
}
