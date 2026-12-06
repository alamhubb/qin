package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Dynamic calls to generated module-class instances must preserve the
 * Qin-visible inherited method shape: array arguments are coerced to the JVM
 * array parameter and omitted optional tail parameters are passed as null.
 */
public final class QinModuleClassInheritedArrayDefaultArgumentSmokeTestMain {
    private QinModuleClassInheritedArrayDefaultArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-inherited-array-default-argument-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class BaseFactory {
                  createObjectExpression(properties: any[] = [], loc?: any, left?: any, right?: any): any {
                    return { count: properties.length, loc, left, right };
                  }
                }

                class ChildFactory extends BaseFactory {
                }

                const factory: any = new ChildFactory();
                export const result = factory.createObjectExpression([{ value: 1 }]);
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassInheritedArrayDefaultArgumentSmoke",
                "inherited-array-default-argument");
        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        Object count = map.get("count");
        if (!(count instanceof Number number) || number.intValue() != 1) {
            throw new IllegalStateException("Expected count=1, got: " + map);
        }
        if (map.get("loc") != null || map.get("left") != null || map.get("right") != null) {
            throw new IllegalStateException("Expected omitted optional parameters to be null, got: " + map);
        }
        System.out.println("QinModuleClassInheritedArrayDefaultArgumentSmokeTestMain OK");
    }
}
