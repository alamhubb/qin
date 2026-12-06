package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves that a source-level zero-argument parent method keeps JavaScript's
 * extra-argument semantics when a child forwards its rest parameter with
 * {@code super.method(...args)}.
 */
public final class QinModuleClassExternalizedSuperZeroAritySpreadSmokeTestMain {
    private QinModuleClassExternalizedSuperZeroAritySpreadSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-externalized-super-zero-arity-spread-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class BaseParser {
                  marker: any = "";

                  saveState(): any {
                    this.marker = "base";
                    return this.marker;
                  }
                }

                class OvsParser extends BaseParser {
                  saveState(...args: any[]): any {
                    return super.saveState(...args);
                  }
                }

                export const result = new OvsParser().saveState("ignored", 42);
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassExternalizedSuperZeroAritySpreadSmoke",
                "externalized-super-zero-arity-spread");
        if (!"base".equals(result)) {
            throw new IllegalStateException("Expected zero-arity super method result, got: " + result);
        }
        System.out.println("QinModuleClassExternalizedSuperZeroAritySpreadSmokeTestMain OK");
    }
}
