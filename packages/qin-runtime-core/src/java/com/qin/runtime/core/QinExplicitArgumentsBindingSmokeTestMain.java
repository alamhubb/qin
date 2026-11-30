package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Exercises arguments as an ordinary binding through the production module-class entry. */
public final class QinExplicitArgumentsBindingSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-explicit-arguments-");
        Path entry = root.resolve("entry.qin");
        Files.writeString(entry, """
                import { ArrayList } from "java:java.util";
                function read(arguments: ArrayList<string>): string {
                    return arguments.get(0);
                }
                function local(): string {
                    const arguments: string = "local";
                    return arguments;
                }
                const values: ArrayList<string> = new ArrayList();
                values.add("parameter");
                export const result = read(values) + "/" + local();
                """, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(entry, root, "probe.QinExplicitArguments", "explicit-arguments-v1");
        if (!"parameter/local".equals(String.valueOf(result))) {
            throw new AssertionError("Unexpected explicit arguments binding result " + result);
        }
        System.out.println("QinExplicitArgumentsBindingSmokeTestMain OK");
    }
}
