package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for object-spread expressions inside generated declaration
 * class methods. Unsupported object spread must not make the whole method
 * disappear from the emitted JVM class.
 */
public final class QinModuleClassDeclarationObjectSpreadMethodSmokeTestMain {
    private QinModuleClassDeclarationObjectSpreadMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-declaration-object-spread-method-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class Holder {
                  cloneName(id: any): any {
                    const copy = { ...id };
                    return copy.name;
                  }

                  value(): any {
                    return this.cloneName({ name: "ok" } as any);
                  }
                }

                export const result = new Holder().value();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassDeclarationObjectSpreadMethodSmoke",
                "declaration-object-spread-method");
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected object-spread method result ok, got: "
                    + QinObjectJsonEncoder.toJson(result));
        }
        System.out.println("QinModuleClassDeclarationObjectSpreadMethodSmokeTestMain OK");
    }
}
