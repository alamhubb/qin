package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmGlobal;

import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class QinFunctionModelArtifactPersistenceSmokeTestMain {
    public static void main(String[] args) throws Exception {
        if (args.length == 2) {
            try (URLClassLoader loader = new URLClassLoader(new URL[]{Path.of(args[0]).toUri().toURL()},
                    QinFunctionModelArtifactPersistenceSmokeTestMain.class.getClassLoader())) {
                Object function = Class.forName(args[1], true, loader).getMethod("run").invoke(null);
                Object value = JavaEsmGlobal.__qin_call__(function);
                if (!(value instanceof Number number) || number.intValue() != 17) {
                    throw new AssertionError("Expected persisted function to return 17, got " + value);
                }
            }
            return;
        }
        Path root = Files.createTempDirectory("qin-function-artifact-");
        Path source = root.resolve("main/main.qin");
        Files.createDirectories(source.getParent());
        Files.writeString(root.resolve("qin.config.js"), "export default { name: 'artifact-smoke', dependencies: {} };",
                StandardCharsets.UTF_8);
        Files.writeString(source, "function value() { const padding = '" + "x".repeat(51_000)
                + "'; return 17; }\nvalue;", StandardCharsets.UTF_8);
        Path classes = root.resolve("classes");
        String name = "com.qin.runtime.generated.PersistedFunction";
        QinBuildResult result = new QinBuildCoordinator().build(new QinBuildRequest(root, source,
                QinBuildTarget.JVM, name, classes, root.resolve("app.js"), false));
        if (result.program().functionModelArtifacts().isEmpty()) {
            throw new AssertionError("Fixture did not externalize its function model");
        }
        Process child = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-XX:-UseJVMCICompiler", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
                "-cp", System.getProperty("java.class.path"),
                QinFunctionModelArtifactPersistenceSmokeTestMain.class.getName(), classes.toString(), name)
                .inheritIO().start();
        if (!child.waitFor(30, TimeUnit.SECONDS) || child.exitValue() != 0) {
            child.destroyForcibly();
            throw new AssertionError("Persisted function model failed in a fresh JVM");
        }
        Method write = QinFullstackMain.class.getDeclaredMethod("writeQinBackendModuleCache", Path.class, String.class);
        Method read = QinFullstackMain.class.getDeclaredMethod("tryUseQinBackendModuleCache", Path.class, String.class, String.class);
        write.setAccessible(true);
        read.setAccessible(true);
        write.invoke(null, classes, "fixture-key");
        if (read.invoke(null, classes, "fixture-key", name) == null) {
            throw new AssertionError("Unchanged backend artifacts did not hit the cache");
        }
        Path resource;
        try (var files = Files.list(classes.resolve("__qin_function_models"))) {
            resource = files.findFirst().orElseThrow();
        }
        Files.writeString(resource, "{}", StandardCharsets.UTF_8);
        if (read.invoke(null, classes, "fixture-key", name) != null) {
            throw new AssertionError("Changed function model did not invalidate the backend cache");
        }
        System.out.println("QinFunctionModelArtifactPersistenceSmokeTestMain passed");
    }
}
