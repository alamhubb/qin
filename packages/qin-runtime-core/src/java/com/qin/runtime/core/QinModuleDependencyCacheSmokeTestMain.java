package com.qin.runtime.core;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinModuleDependencyCacheSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-dependency-cache-");
        Path entry = root.resolve("main.qin");
        Path dependency = root.resolve("value.qin");
        Files.writeString(entry, "import { value } from './value.qin';\nvalue;\n", StandardCharsets.UTF_8);
        Files.writeString(dependency, "export const value = 7;", StandardCharsets.UTF_8);
        QinInMemoryJvmRunner runner = new QinInMemoryJvmRunner();
        verify(runner, entry, root, 7, "module-class compile start");
        verify(runner, entry, root, 7, "module-class compile cache hit");
        verify(new QinInMemoryJvmRunner(), entry, root, 7, "module-class disk cache hit");
        Files.writeString(dependency, "export const value = 9;", StandardCharsets.UTF_8);
        verify(runner, entry, root, 9, "module-class compile start");
        verify(new QinInMemoryJvmRunner(), entry, root, 9, "module-class disk cache hit");
        System.out.println("QinModuleDependencyCacheSmokeTestMain passed");
    }

    private static void verify(QinInMemoryJvmRunner runner, Path entry, Path root,
                               int expected, String marker) throws Exception {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Object result;
        try (PrintStream capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            result = runner.compileAndRunModuleClasses(entry, root, "com.qin.runtime.generated.DependencyCache");
        } finally {
            System.setOut(original);
        }
        if (!(result instanceof Number number) || number.intValue() != expected
                || !bytes.toString(StandardCharsets.UTF_8).contains(marker)) {
            throw new AssertionError("Dependency cache expected " + expected + " and " + marker
                    + ", got " + result + "\n" + bytes.toString(StandardCharsets.UTF_8));
        }
    }
}
