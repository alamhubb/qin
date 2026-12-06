package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class QinJavaSdkJsPackageSmokeTestMain {
    private QinJavaSdkJsPackageSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-node-sdk-");
        Path sdk = Files.createDirectories(root.resolve("java-sdk/src"));
        Files.writeString(sdk.resolve("../qin.config.js"), "export default { entry: 'src/index.ts' };\n");
        Files.writeString(sdk.resolve("index.ts"), """
                import { increment } from './helper.js';
                const start: number = 41;
                export const answer = increment(start as number);
                """);
        Files.writeString(sdk.resolve("helper.ts"), """
                export function increment(value: number): number {
                  return value + 1;
                }
                """);

        new QinJavaProjectJsCompiler().writeJavaSdkJsPackage(root.resolve("generated/parser"));

        Path verifier = root.resolve("generated/java-sdk-js/verify.mjs");
        Files.writeString(verifier, """
                import assert from 'node:assert/strict';
                import { answer } from '@qin/java-sdk-js';
                assert.equal(answer, 42);
                """);
        Path nodeLog = root.resolve("node.log");
        Process node = new ProcessBuilder("node", verifier.toString())
                .redirectErrorStream(true).redirectOutput(nodeLog.toFile()).start();
        try {
            if (!node.waitFor(15, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Node Java SDK smoke timed out");
            }
            if (node.exitValue() != 0) {
                throw new IllegalStateException(Files.readString(nodeLog, StandardCharsets.UTF_8));
            }
        } finally {
            if (node.isAlive()) {
                node.destroyForcibly();
            }
        }
        System.out.println("QinJavaSdkJsPackageSmokeTestMain OK");
    }
}
