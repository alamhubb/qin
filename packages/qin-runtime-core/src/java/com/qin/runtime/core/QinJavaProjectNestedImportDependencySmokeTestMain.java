package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class QinJavaProjectNestedImportDependencySmokeTestMain {
    private QinJavaProjectNestedImportDependencySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path workspaceRoot = qinRoot.getParent();
        List<Path> sourceRoots = List.of(
                workspaceRoot.resolve("slime").resolve("java-slime").resolve("slime-parser")
                        .resolve("src").resolve("main").resolve("java"),
                workspaceRoot.resolve("slime").resolve("java-slime").resolve("slime-token")
                        .resolve("src").resolve("main").resolve("java"),
                workspaceRoot.resolve("slime").resolve("java-slime").resolve("subhuti-java")
                        .resolve("src").resolve("main").resolve("java"));
        QinJavaProjectJsCompiler compiler = new QinJavaProjectJsCompiler();
        Map<String, Path> dependencies = compiler.sourceDependencyFiles(
                sourceRoots,
                "com.slime.parser.identifier.SlimeIdentifierStaticGrammar");
        require(dependencies.containsKey("com.slime.parser.base.SlimeJavascriptParserBase"),
                "nested imported Java source dependency is discovered");

        Path outputRoot = Files.createTempDirectory("qin-java-nested-import-dependency-");
        List<QinJavaProjectJsCompiler.EsmFileOutput> outputs = compiler.compileSuperclassClosureEsmTsFiles(
                sourceRoots,
                "com.slime.parser.identifier.SlimeIdentifierStaticGrammar",
                outputRoot);
        Map<String, QinJavaProjectJsCompiler.EsmFileOutput> byBinaryName = outputs.stream()
                .collect(Collectors.toMap(QinJavaProjectJsCompiler.EsmFileOutput::binaryName, output -> output));
        QinJavaProjectJsCompiler.EsmFileOutput output =
                byBinaryName.get("com.slime.parser.identifier.SlimeIdentifierStaticGrammar");
        require(output != null, "SlimeIdentifierStaticGrammar generated output");
        require(output.code().contains("com_slime_parser_base_SlimeJavascriptParserBase$ExpressionParams"),
                "generated code references nested ExpressionParams");
        require(output.code().contains("from \"../base/SlimeJavascriptParserBase.ts\""),
                "generated code imports nested ExpressionParams owner module");
        System.out.println("QinJavaProjectNestedImportDependencySmokeTestMain OK");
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
