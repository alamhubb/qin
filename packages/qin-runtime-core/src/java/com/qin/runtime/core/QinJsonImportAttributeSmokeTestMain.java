package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJsonImportAttributeSmokeTestMain {
    private QinJsonImportAttributeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-json-import-attribute-");
        Path source = root.resolve("main.qin");
        Files.writeString(root.resolve("data.json"), "{\"n\":42}");
        Files.writeString(source, """
                import value from './data.json' with { type: 'json' };
                export const result = value.n === 42;
                """);
        QinBuildRequest request = new QinBuildRequest(root, source, QinBuildTarget.JVM,
                "probe.QinJsonImport", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected JVM class output");
        }
        Object result;
        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {request.classOutputDir().toUri().toURL()},
                QinJsonImportAttributeSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected JSON import result: " + result);
        }
        System.out.println("QinJsonImportAttributeSmokeTestMain passed.");
    }
}
