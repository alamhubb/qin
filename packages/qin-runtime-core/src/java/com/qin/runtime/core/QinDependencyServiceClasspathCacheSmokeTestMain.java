package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinDependencyServiceClasspathCacheSmokeTestMain {
    private QinDependencyServiceClasspathCacheSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-dependency-service-smoke-");
        Path qinDir = root.resolve(".qin");
        Files.createDirectories(qinDir);
        Path cacheFile = qinDir.resolve("classpath.json");
        Files.writeString(cacheFile, """
                {
                  "classpath": [
                    "D:/project/qkyproject/qinall/qin/packages/qin-lang-ir/build/classes",
                    "D:/project/qkyproject/qinall/qin/packages/qin-lang-backend-jvm/build/classes"
                  ],
                  "localProjects": [],
                  "lastUpdated": "2026-07-25T00:00:00Z"
                }
                """, StandardCharsets.UTF_8);

        QinDependencyService service = new QinDependencyService();
        QinResolvedDependencies dependencies = service.resolve(root);
        List<String> classpath = dependencies.classpathEntries();

        require(classpath.size() == 2, "expected 2 classpath entries, got " + classpath.size());
        require(classpath.get(0).contains("qin-lang-ir/build/classes"), "missing qin-lang-ir entry");
        require(classpath.get(1).contains("qin-lang-backend-jvm/build/classes"), "missing qin-lang-backend-jvm entry");
        System.out.println("QinDependencyServiceClasspathCacheSmokeTestMain passed.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
