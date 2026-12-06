package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class QinJavaProjectTryCatchEsmSmokeTestMain {
    private QinJavaProjectTryCatchEsmSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path workspaceRoot = qinRoot.getParent();
        List<Path> sourceRoots = List.of(
                workspaceRoot.resolve("slime").resolve("java-slime").resolve("subhuti-java")
                        .resolve("src").resolve("main").resolve("java"));
        Path root = Files.createTempDirectory("qin-java-try-catch-esm-");
        Path outputRoot = root.resolve("generated");
        List<QinJavaProjectJsCompiler.EsmFileOutput> outputs = new QinJavaProjectJsCompiler()
                .compileSuperclassClosureEsmTsFiles(
                        sourceRoots,
                        "com.subhuti.lookahead.SubhutiTokenConsumer",
                        outputRoot);
        Map<String, QinJavaProjectJsCompiler.EsmFileOutput> byBinaryName = outputs.stream()
                .collect(Collectors.toMap(QinJavaProjectJsCompiler.EsmFileOutput::binaryName, output -> output));
        QinJavaProjectJsCompiler.EsmFileOutput output =
                byBinaryName.get("com.subhuti.lookahead.SubhutiTokenConsumer");
        require(output != null, "SubhutiTokenConsumer output in " + byBinaryName.keySet());
        String code = output.code();
        require(code.contains("catch (__qin_caught)"),
                "multi-catch Java try emits one JavaScript catch dispatcher");
        require(code.contains("if (__qin_caught instanceof __QinJavaLangReflectInvocationTargetException)"),
                "first Java catch type guard is emitted");
        require(code.contains("} else if (__qin_caught instanceof __QinJavaLangException)"),
                "second Java catch type guard is emitted");
        require(!code.contains("try {\n      return this.consume(tokenName, mode);\n    }\n    return null;"),
                "single catch Java try does not drop catch body");
        require(code.contains("catch (__qin_caught)")
                        || code.contains("catch (e)")
                        || code.contains("catch (exception)")
                        || code.contains("catch (error)"),
                "generated code contains catch syntax");
        System.out.println("QinJavaProjectTryCatchEsmSmokeTestMain OK");
    }

    private static Path findQinRoot() {
        Path search = Path.of("").toAbsolutePath().normalize();
        while (search != null) {
            if (Files.isDirectory(search.resolve("packages").resolve("qin-runtime-core"))
                    && Files.isDirectory(search.resolve("packages").resolve("qin-language"))
                    && Files.isRegularFile(search.resolve("qin.config.js"))) {
                return search;
            }
            search = search.getParent();
        }
        throw new IllegalStateException("Cannot find Qin repo root");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
