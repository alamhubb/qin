package com.qin.lang.cli;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinCompileRunSmokeTestMain {
    private QinCompileRunSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-compile-run-");
        Files.writeString(root.resolve("base.mjs"), "export const base = 40;");
        Files.writeString(root.resolve("add.js"),
                "import { base } from './base.mjs'; export const sum = base + 2;");
        Files.writeString(root.resolve("typed.ts"),
                "import { sum } from './add.js'; export const typed: number = sum;");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, "import { typed } from './typed.ts'; export const result = typed;");

        Path classes = root.resolve("classes");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream previousOut = System.out;
        Thread thread = Thread.currentThread();
        ClassLoader previousLoader = thread.getContextClassLoader();
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            QinCompileMain.main(new String[]{"--file", entry.toString(),
                    "--class", "probe.Mixed", "--out", classes.toString(), "--run"});
        } finally {
            System.setOut(previousOut);
        }

        String text = output.toString(StandardCharsets.UTF_8);
        if (!Files.isRegularFile(classes.resolve("probe/Mixed.class"))
                || text.lines().noneMatch(line -> line.matches("run\\(\\) result: 42(?:\\.0)?"))) {
            throw new IllegalStateException("Expected a JVM class and a result of 42:\n" + text);
        }
        if (thread.getContextClassLoader() != previousLoader) {
            throw new IllegalStateException("The CLI did not restore the thread context class loader");
        }
        System.out.println("QinCompileRunSmokeTestMain passed.");
    }
}
