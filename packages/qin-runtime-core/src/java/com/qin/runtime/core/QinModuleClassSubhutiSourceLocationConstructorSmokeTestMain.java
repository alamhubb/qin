package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for generated constructor delegation where shorter
 * constructors pass null into boxed/String/Boolean slots of the full
 * constructor.
 */
public final class QinModuleClassSubhutiSourceLocationConstructorSmokeTestMain {
    private QinModuleClassSubhutiSourceLocationConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path parserRoot = Path.of("packages", "qin-language", "generated", "qin-parser-ts")
                .toAbsolutePath()
                .normalize();
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-source-location-constructor-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_struct_SubhutiPosition as SubhutiPosition }
                  from "../../../com/subhuti/struct/SubhutiPosition.ts";
                import { com_subhuti_struct_SubhutiSourceLocation as SubhutiSourceLocation }
                  from "../../../com/subhuti/struct/SubhutiSourceLocation.ts";

                const start = new SubhutiPosition(1, 1, 0);
                const end = new SubhutiPosition(1, 2, 1);
                const location = SubhutiSourceLocation.of(start, end);
                if (location.getNewLine() !== null) {
                  throw new Error("delegated Boolean slot should preserve null");
                }
                if (location.getStart().getIndex() !== 0 || location.getEnd().getIndex() !== 1) {
                  throw new Error("delegated source location positions were not preserved");
                }

                "ok";
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiSourceLocationConstructorSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected generated SubhutiSourceLocation constructor smoke ok, got: "
                    + result);
        }
        System.out.println("QinModuleClassSubhutiSourceLocationConstructorSmokeTestMain OK");
    }
}
