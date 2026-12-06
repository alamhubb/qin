package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class QinJavaProjectTryWithResourcesEsmSmokeTestMain {
    private QinJavaProjectTryWithResourcesEsmSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path workspaceRoot = qinRoot.getParent();
        List<Path> sourceRoots = List.of(
                workspaceRoot.resolve("slime").resolve("java-slime").resolve("subhuti-java")
                        .resolve("src").resolve("main").resolve("java"));
        Path root = Files.createTempDirectory("qin-java-try-with-resources-esm-");
        Path outputRoot = root.resolve("generated");
        List<QinJavaProjectJsCompiler.EsmFileOutput> outputs = new QinJavaProjectJsCompiler()
                .compileSuperclassClosureEsmTsFiles(
                        sourceRoots,
                        "com.subhuti.parser.SubhutiStaticGrammarPlan",
                        outputRoot);
        Map<String, QinJavaProjectJsCompiler.EsmFileOutput> byBinaryName = outputs.stream()
                .collect(Collectors.toMap(QinJavaProjectJsCompiler.EsmFileOutput::binaryName, output -> output));
        QinJavaProjectJsCompiler.EsmFileOutput output =
                byBinaryName.get("com.subhuti.parser.SubhutiStaticGrammarPlan");
        require(output != null, "SubhutiStaticGrammarPlan output in " + byBinaryName.keySet());
        String code = output.code();
        require(code.contains("let output = null;"),
                "try-with-resources output binding is declared outside the generated try body");
        require(code.contains("output = new __QinJavaIoDataOutputStream"),
                "try-with-resources output initializer is emitted as an assignment");
        require(code.contains("if (output != null) output.close();"),
                "try-with-resources output close is emitted in finally");
        require(code.contains("let input = null;"),
                "try-with-resources input binding is declared outside the generated try body");
        require(code.contains("input = new __QinJavaIoDataInputStream"),
                "try-with-resources input initializer is emitted as an assignment");
        require(code.contains("if (input != null) input.close();"),
                "try-with-resources input close is emitted in finally");
        require(!code.contains("try {\n        output.writeInt"),
                "try-with-resources body is not emitted as a bare nested try without resource setup");
        require(!code.contains("try {\n      output.writeInt"),
                "try-with-resources body is not emitted as a bare nested try without resource setup");
        System.out.println("QinJavaProjectTryWithResourcesEsmSmokeTestMain OK");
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
