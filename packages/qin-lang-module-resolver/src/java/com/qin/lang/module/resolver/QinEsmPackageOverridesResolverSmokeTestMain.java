package com.qin.lang.module.resolver;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinEsmPackageOverridesResolverSmokeTestMain {
    private QinEsmPackageOverridesResolverSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-esm-package-overrides-resolver-");
        Files.writeString(root.resolve("qin.config.js"), """
                export default {
                  name: "qin-esm-package-overrides-resolver",
                  packageOverrides: {
                    "subhuti": "./local-subhuti",
                    "cssts-compiler": "./local-cssts"
                  }
                }
                """, StandardCharsets.UTF_8);

        Path importerDir = root.resolve("packages").resolve("consumer").resolve("src");
        Files.createDirectories(importerDir);
        Files.writeString(root.resolve("packages").resolve("consumer").resolve("package.json"), """
                {
                  "name": "consumer",
                  "version": "0.0.0-local",
                  "type": "module",
                  "dependencies": {
                    "subhuti": "file:../../external-dynamic-subhuti",
                    "@qin/generated-qin-parser-ts": "file:../../generated-qin-parser"
                  }
                }
                """, StandardCharsets.UTF_8);
        Path importer = importerDir.resolve("index.ts");
        Files.writeString(importer, """
                import { createRegToken } from "subhuti"
                import { SlimeTokenConsumer } from "@qin/generated-qin-parser-ts"
                export const value = createRegToken
                export const consumer = SlimeTokenConsumer
                """, StandardCharsets.UTF_8);

        Path packageRoot = root.resolve("local-subhuti");
        Files.createDirectories(packageRoot.resolve("src"));
        Files.writeString(packageRoot.resolve("package.json"), """
                {
                  "name": "subhuti",
                  "version": "0.0.0-local",
                  "type": "module",
                  "main": "./dist/index.mjs"
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(packageRoot.resolve("qin.config.js"), """
                export default {
                  name: "subhuti",
                  entry: "src/index.ts"
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(packageRoot.resolve("src").resolve("index.ts"), """
                export const createRegToken = "ok"
                """, StandardCharsets.UTF_8);
        Path localFieldPackageRoot = root.resolve("local-cssts");
        Files.createDirectories(localFieldPackageRoot.resolve("src"));
        Files.writeString(localFieldPackageRoot.resolve("package.json"), """
                {
                  "name": "cssts-compiler",
                  "version": "0.0.0-local",
                  "type": "module",
                  "local": "./src/index.ts",
                  "exports": {
                    ".": {
                      "import": "./dist/index.mjs",
                      "default": "./dist/index.mjs"
                    }
                  }
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(localFieldPackageRoot.resolve("src").resolve("index.ts"), """
                export const transformCssTs = "local"
                """, StandardCharsets.UTF_8);
        Path dynamicSubhutiRoot = root.resolve("packages").resolve("external-dynamic-subhuti");
        Files.createDirectories(dynamicSubhutiRoot);
        Files.writeString(dynamicSubhutiRoot.resolve("package.json"), """
                {
                  "name": "subhuti",
                  "version": "0.0.0-dynamic",
                  "type": "module",
                  "main": "./dynamic.js"
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(dynamicSubhutiRoot.resolve("dynamic.js"), """
                export const createRegToken = "dynamic"
                """, StandardCharsets.UTF_8);
        Path generatedPackageRoot = root.resolve("generated-qin-parser");
        Files.createDirectories(generatedPackageRoot);
        Files.writeString(generatedPackageRoot.resolve("package.json"), """
                {
                  "name": "@qin/generated-qin-parser-ts",
                  "version": "0.0.0-generated",
                  "type": "module",
                  "exports": {
                    ".": {
                      "import": "./index.ts",
                      "default": "./index.ts"
                    }
                  }
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(generatedPackageRoot.resolve("index.ts"), """
                export const SlimeTokenConsumer = "generated"
                """, StandardCharsets.UTF_8);

        Path resolved = new QinEsmSpecifierResolver().resolveModule(importer, "subhuti");
        Path expected = packageRoot.resolve("src").resolve("index.ts").toAbsolutePath().normalize();
        if (!expected.equals(resolved)) {
            throw new IllegalStateException("Expected package override to resolve to "
                    + expected
                    + ", got "
                    + resolved);
        }
        Path resolvedGenerated = new QinEsmSpecifierResolver().resolveModule(importer, "@qin/generated-qin-parser-ts");
        Path expectedGenerated = generatedPackageRoot.resolve("index.ts").toAbsolutePath().normalize();
        if (!expectedGenerated.equals(resolvedGenerated)) {
            throw new IllegalStateException("Expected scoped file dependency to resolve to "
                    + expectedGenerated
                    + ", got "
                    + resolvedGenerated);
        }
        Path externalOverridePackage = Files.createTempDirectory("qin-external-override-package-");
        Files.createDirectories(externalOverridePackage.resolve("src"));
        Files.writeString(externalOverridePackage.resolve("package.json"), """
                {
                  "name": "external-override-package",
                  "version": "0.0.0-external",
                  "type": "module",
                  "dependencies": {
                    "subhuti": "file:%s",
                    "glogjs": "file:%s"
                  }
                }
                """.formatted(
                        dynamicSubhutiRoot.toAbsolutePath().normalize().toString().replace('\\', '/'),
                        root.resolve("dynamic-glogjs").toAbsolutePath().normalize().toString().replace('\\', '/')),
                StandardCharsets.UTF_8);
        Path dynamicGlogRoot = root.resolve("dynamic-glogjs");
        Files.createDirectories(dynamicGlogRoot);
        Files.writeString(dynamicGlogRoot.resolve("package.json"), """
                {
                  "name": "glogjs",
                  "version": "0.0.0-dynamic",
                  "type": "module",
                  "main": "./dynamic.js"
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(dynamicGlogRoot.resolve("dynamic.js"), """
                export default "dynamic-glog"
                """, StandardCharsets.UTF_8);
        Path qinHostGlogRoot = root.resolve(".qin")
                .resolve("runtime")
                .resolve("npm-host")
                .resolve("node_modules")
                .resolve("glogjs");
        Files.createDirectories(qinHostGlogRoot);
        Files.writeString(qinHostGlogRoot.resolve("package.json"), """
                {
                  "name": "glogjs",
                  "version": "0.0.0-qin-host",
                  "type": "module",
                  "main": "./index.ts"
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(qinHostGlogRoot.resolve("index.ts"), """
                export default "qin-host-glog"
                """, StandardCharsets.UTF_8);
        Path externalImporter = externalOverridePackage.resolve("src").resolve("index.ts");
        Files.writeString(externalImporter, """
                import { createRegToken } from "subhuti"
                export const value = createRegToken
                """, StandardCharsets.UTF_8);
        Path resolvedExternalOverride = new QinEsmSpecifierResolver(root).resolveModule(externalImporter, "subhuti");
        if (!expected.equals(resolvedExternalOverride)) {
            throw new IllegalStateException("Expected project package override to apply inside external package "
                    + expected
                    + ", got "
                    + resolvedExternalOverride);
        }
        Path resolvedLocalFieldOverride = new QinEsmSpecifierResolver(root)
                .resolveModule(externalImporter, "cssts-compiler");
        Path expectedLocalFieldOverride = localFieldPackageRoot.resolve("src").resolve("index.ts")
                .toAbsolutePath()
                .normalize();
        if (!expectedLocalFieldOverride.equals(resolvedLocalFieldOverride)) {
            throw new IllegalStateException("Expected package override local field to resolve to "
                    + expectedLocalFieldOverride
                    + ", got "
                    + resolvedLocalFieldOverride);
        }
        Path resolvedQinHostGlog = new QinEsmSpecifierResolver(root).resolveModule(externalImporter, "glogjs");
        Path expectedQinHostGlog = qinHostGlogRoot.resolve("index.ts").toAbsolutePath().normalize();
        if (!expectedQinHostGlog.equals(resolvedQinHostGlog)) {
            throw new IllegalStateException("Expected project Qin npm-host shim to win over nested file dependency "
                    + expectedQinHostGlog
                    + ", got "
                    + resolvedQinHostGlog);
        }

        System.out.println("QinEsmPackageOverridesResolverSmokeTestMain OK");
    }
}
