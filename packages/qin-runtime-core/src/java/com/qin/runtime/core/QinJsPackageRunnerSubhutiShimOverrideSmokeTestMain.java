package com.qin.runtime.core;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves the generated subhuti shim follows the project-level generated parser
 * package override instead of pinning its manifest to an older generated tree.
 */
public final class QinJsPackageRunnerSubhutiShimOverrideSmokeTestMain {
    private QinJsPackageRunnerSubhutiShimOverrideSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-subhuti-generated-override-");
        Files.writeString(root.resolve("qin.config.js"), """
                export default {
                  name: "com.qin.smoke:subhuti-generated-override",
                  version: "0.1.0",
                  packageOverrides: {
                    "@qin/generated-qin-parser-ts": "./fresh-generated-parser"
                  }
                }
                """, StandardCharsets.UTF_8);

        Path freshGeneratedParser = root.resolve("fresh-generated-parser");
        Files.createDirectories(freshGeneratedParser);
        Files.writeString(freshGeneratedParser.resolve("package.json"), """
                {
                  "name": "@qin/generated-qin-parser-ts",
                  "version": "0.0.0-fresh-override",
                  "type": "module",
                  "main": "./index.ts"
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(freshGeneratedParser.resolve("fresh-sentinel.txt"), "fresh override\n", StandardCharsets.UTF_8);

        Path wrapperDir = root.resolve(".qin").resolve("runtime").resolve("npm-host");
        Files.createDirectories(wrapperDir);
        Method materialize = QinJsPackageRunner.class.getDeclaredMethod(
                "materializeWorkspaceDependencies",
                Path.class,
                Path.class,
                String.class);
        materialize.setAccessible(true);
        materialize.invoke(
                new QinJsPackageRunner(),
                root,
                wrapperDir,
                """
                import { SubhutiParser } from "subhuti"
                ;({ SubhutiParser })
                """);

        Path subhutiDir = wrapperDir.resolve("node_modules").resolve("subhuti");
        String shimManifest = Files.readString(subhutiDir.resolve("package.json"), StandardCharsets.UTF_8);
        require(shimManifest.contains("fresh-generated-parser"),
                "subhuti shim generated parser dependency did not point at project override: " + shimManifest);
        require(!shimManifest.contains("packages/qin-language/generated/qin-parser-ts"),
                "subhuti shim still points at the old generated parser package: " + shimManifest);
        require(Files.isRegularFile(wrapperDir
                        .resolve("node_modules")
                        .resolve("@qin")
                        .resolve("generated-qin-parser-ts")
                        .resolve("fresh-sentinel.txt")),
                "subhuti shim did not materialize the fresh generated parser override");

        System.out.println("QinJsPackageRunnerSubhutiShimOverrideSmokeTestMain OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
