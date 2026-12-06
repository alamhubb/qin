package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves Qin-owned Set<T> can satisfy a static Iterable<T> parameter on the
 * JVM module-class path without falling back to broad dynamic method support.
 */
public final class QinModuleClassSetIterableStaticMethodSmokeTestMain {
    private QinModuleClassSetIterableStaticMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path projectRoot = Path.of("packages", "qin-runtime-core", ".qin", "set-iterable-static-method-smoke")
                .toAbsolutePath()
                .normalize()
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(projectRoot);
        Path entry = projectRoot.resolve("Entry.ts");
        Files.writeString(entry, """
                class RuntimeStoreProbe {
                  static countUsedStyles(names: Iterable<string>): number {
                    let total = 0
                    for (const name of names) {
                      total = total + 1
                    }
                    return total
                  }

                  static run(): number {
                    const localUsedAtoms = new Set<string>()
                    localUsedAtoms.add("displayFlex")
                    return RuntimeStoreProbe.countUsedStyles(localUsedAtoms)
                  }
                }

                RuntimeStoreProbe.run();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                projectRoot,
                "probe.QinModuleClassSetIterableStaticMethodSmoke",
                "",
                projectRoot.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!Double.valueOf(1.0d).equals(result)) {
            throw new IllegalStateException("Expected one used style, got: " + result);
        }
        System.out.println("QinModuleClassSetIterableStaticMethodSmokeTestMain OK");
    }
}
