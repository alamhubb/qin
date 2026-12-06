package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves that a child rest parameter statically expands into the fixed parent
 * parameter list for {@code super.method(...args)} calls on JVM module classes.
 */
public final class QinModuleClassExternalizedSuperFixedAritySpreadSmokeTestMain {
    private QinModuleClassExternalizedSuperFixedAritySpreadSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-externalized-super-fixed-arity-spread-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class BaseParser {
                  saveState(index: number, line: number, column: number, mode: any): any {
                    return mode + "-" + (index + line + column);
                  }
                }

                class OvsParser extends BaseParser {
                  saveState(...args: any[]): any {
                    return super.saveState(...args);
                  }
                }

                export const result = new OvsParser().saveState(3, 4, 5, "mode");
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassExternalizedSuperFixedAritySpreadSmoke",
                "externalized-super-fixed-arity-spread");
        if (!"mode-12".equals(result)) {
            throw new IllegalStateException("Expected fixed-arity super method result, got: " + result);
        }
        System.out.println("QinModuleClassExternalizedSuperFixedAritySpreadSmokeTestMain OK");
    }
}
