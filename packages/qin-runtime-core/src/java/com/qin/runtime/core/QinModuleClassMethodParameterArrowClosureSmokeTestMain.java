package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for Java SDK stream-style helpers compiled to JVM module
 * classes. A method parameter must be visible to an arrow function created
 * inside that method; otherwise helpers such as
 * __QinJavaUtilStream.allMatch(predicate) lose predicate when the inner
 * item => predicate(item) callback runs.
 */
public final class QinModuleClassMethodParameterArrowClosureSmokeTestMain {
    private QinModuleClassMethodParameterArrowClosureSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of("packages", "qin-language")
                .toAbsolutePath()
                .normalize();
        Path probeDir = root
                .resolve(".qin")
                .resolve("module-class-method-parameter-arrow-closure-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("main.ts");
        Files.writeString(entry, """
                class PredicateCaptureProbe {
                  allMatch(predicate: any): boolean {
                    const items: any = [1, 2, 3]
                    return items.every((item: any) => predicate(item))
                  }
                }

                const probe = new PredicateCaptureProbe()
                probe.allMatch((value: any) => value > 0)
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "com.qin.runtime.generated.ModuleClassMethodParameterArrowClosureSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected captured predicate result true, got: " + result);
        }
        System.out.println("QinModuleClassMethodParameterArrowClosureSmokeTestMain OK");
    }
}
