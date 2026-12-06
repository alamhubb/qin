package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for generated SubhutiStaticGrammar.alt(...sequence) through
 * Qin JVM module-class execution without pulling the full Slime grammar owner.
 */
public final class QinModuleClassSubhutiStaticGrammarAltSmokeTestMain {
    private QinModuleClassSubhutiStaticGrammarAltSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path parserRoot = Path.of("packages", "qin-language", "generated", "qin-parser-ts")
                .toAbsolutePath()
                .normalize();
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-static-grammar-alt-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar } from "../../../com/subhuti/parser/SubhutiStaticGrammar.ts";

                const alternative = SubhutiStaticGrammar.alt(SubhutiStaticGrammar.action("probe.action"));
                alternative;
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiStaticGrammarAltSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (result == null) {
            throw new IllegalStateException("Expected SubhutiStaticGrammar.alt(...) result");
        }
        System.out.println("QinModuleClassSubhutiStaticGrammarAltSmokeTestMain OK");
    }
}
