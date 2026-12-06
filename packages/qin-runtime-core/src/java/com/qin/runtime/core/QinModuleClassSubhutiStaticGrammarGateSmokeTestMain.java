package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for generated SubhutiStaticGrammar.gate(...sequence) through
 * Qin JVM module-class execution without pulling the full Slime grammar owner.
 */
public final class QinModuleClassSubhutiStaticGrammarGateSmokeTestMain {
    private QinModuleClassSubhutiStaticGrammarGateSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path parserRoot = Path.of("packages", "qin-language", "generated", "qin-parser-ts")
                .toAbsolutePath()
                .normalize();
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-static-grammar-gate-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar } from "../../../com/subhuti/parser/SubhutiStaticGrammar.ts";

                const gated = SubhutiStaticGrammar.gate("probe.gate", SubhutiStaticGrammar.action("probe.action"));
                gated;
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiStaticGrammarGateSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (result == null) {
            throw new IllegalStateException("Expected SubhutiStaticGrammar.gate(...) result");
        }
        System.out.println("QinModuleClassSubhutiStaticGrammarGateSmokeTestMain OK");
    }
}
