package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinNumberMapClosureSmokeTestMain {
    public static String explicitInteger(Integer value) {
        return value.getClass().getName() + ":" + value;
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { TreeMap } from "java:java.util";
                import { QinNumberMapClosureSmokeTestMain } from "java:com.qin.runtime.core";
                const values: TreeMap<number, string> = new TreeMap();
                values.put(7, "seven");
                values.put(1.5, "fraction");
                values.put(2147483648, "large");
                function read(): string {
                    return values.get(7) + "/" + values.get(1.5) + "/" + values.get(2147483648);
                }
                export const result = read() + "/" + QinNumberMapClosureSmokeTestMain.explicitInteger(7);
                """;
        Path root = Files.createTempDirectory("qin-number-map-closure-");
        Path entry = root.resolve("entry.qin");
        Files.writeString(entry, source, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(entry, root, "probe.QinNumberMapClosure", "number-map-closure-v1");
        String expected = "seven/fraction/large/java.lang.Integer:7";
        if (!expected.equals(result)) throw new AssertionError("Expected " + expected + ", got " + result);
        System.out.println("QinNumberMapClosureSmokeTestMain OK");
    }
}
