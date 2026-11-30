package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJsonBuiltinCompositionSmokeTestMain {
    private QinJsonBuiltinCompositionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-json-composition-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                const text = JSON.stringify({ n: 42, empty: null, items: [1, 2] });
                const parsed = JSON.parse(text);
                const direct = JSON.parse(JSON.stringify({ n: 7 }));
                function read(value: string) { return JSON.parse(value).n; }
                let invalid = false;
                try { JSON.parse('{broken'); } catch (error) { invalid = true; }
                let nonString = false;
                try { JSON.parse(42); } catch (error) { nonString = true; }
                export const result = parsed.n === 42 && parsed.empty === null
                    && parsed.items.length === 2 && direct.n === 7
                    && read('{"n":9}') === 9 && JSON.parse('null') === null
                    && JSON.parse(null) === null && invalid && nonString;
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinJsonComposition", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected JVM class output");
        }
        Object result;
        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {request.classOutputDir().toUri().toURL()},
                QinJsonBuiltinCompositionSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        if (!Boolean.TRUE.equals(result)) throw new IllegalStateException("Unexpected JSON result: " + result);
        System.out.println("QinJsonBuiltinCompositionSmokeTestMain passed.");
    }
}
