package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URLClassLoader;
import java.net.URL;

public final class QinModulePrivateClassBindingSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-private-class-binding-");
        Files.writeString(root.resolve("first.qin"), """
                import { Pattern } from "java:java.util.regex";
                const DECIMAL: Pattern = Pattern.compile("first");
                let count: number = 1;
                export class First {
                    read(): string { return DECIMAL.pattern() + "/" + count; }
                    later(): any { return () => DECIMAL.pattern() + "/" + count; }
                }
                export function bump(): void { count += 1; }
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("second.qin"), """
                import { Pattern } from "java:java.util.regex";
                const DECIMAL: Pattern = Pattern.compile("second");
                let count: number = 10;
                export class Second {
                    read(): string { return DECIMAL.pattern() + "/" + count; }
                }
                export function bump(): void { count += 1; }
                """, StandardCharsets.UTF_8);
        Path entry = root.resolve("entry.qin");
        Files.writeString(entry, """
                import { First, bump as firstBump } from "./first.qin";
                import { Second, bump as secondBump } from "./second.qin";
                const first = new First();
                const second = new Second();
                const deferred = first.later();
                const before = first.read() + "/" + second.read();
                firstBump();
                secondBump();
                export const result = before + "/" + first.read() + "/" + second.read() + "/" + deferred();
                """, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(entry, root, "probe.QinModulePrivateClassBinding", "private-class-binding-v1");
        if (!"first/1/second/10/first/2/second/11/first/2".equals(result)) {
            throw new AssertionError("Module binding collision " + result);
        }
        Files.writeString(entry, Files.readString(entry) + """

                if (result !== "first/1/second/10/first/2/second/11/first/2") throw "built module binding collision";
                """);
        Path output = root.resolve("classes");
        new QinBuildCoordinator().build(new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinPrivateBindingBuild", output, root.resolve("unused.js"), false));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {output.toUri().toURL()},
                QinModulePrivateClassBindingSmokeTestMain.class.getClassLoader())) {
            loader.loadClass("probe.QinPrivateBindingBuild").getMethod("run").invoke(null);
        }
        System.out.println("QinModulePrivateClassBindingSmokeTestMain OK");
    }
}
