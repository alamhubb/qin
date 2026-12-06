package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class QinJavaProjectSubhutiStaticGrammarPlanSwitchNoFallthroughSmokeTestMain {
    private QinJavaProjectSubhutiStaticGrammarPlanSwitchNoFallthroughSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path workspaceRoot = qinRoot.getParent();
        List<Path> sourceRoots = List.of(
                workspaceRoot.resolve("slime").resolve("java-slime").resolve("subhuti-java")
                        .resolve("src").resolve("main").resolve("java"));
        Path root = Files.createTempDirectory("qin-java-switch-no-fallthrough-esm-");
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
        requireNonFallthroughSwitchCase(
                code,
                "static writeCompiledLookahead",
                "CompiledLookaheadKind.__qin_field_LL1",
                "CompiledLookaheadKind.__qin_field_VALUE_AWARE_LL1");
        requireNonFallthroughSwitchCase(
                code,
                "static writeCompiledLookahead",
                "CompiledLookaheadKind.__qin_field_VALUE_AWARE_LL1",
                "CompiledLookaheadKind.__qin_field_LLK");
        requireNonFallthroughSwitchCase(
                code,
                "static writeCompiledLookahead",
                "CompiledLookaheadKind.__qin_field_LLK",
                "  static readCompiledLookahead");
        System.out.println("QinJavaProjectSubhutiStaticGrammarPlanSwitchNoFallthroughSmokeTestMain OK");
    }

    private static void requireNonFallthroughSwitchCase(
            String code,
            String methodMarker,
            String caseMarker,
            String nextMarker) {
        int methodIndex = code.indexOf(methodMarker);
        require(methodIndex >= 0, methodMarker + " exists in generated TS");
        int caseIndex = code.indexOf(caseMarker, methodIndex);
        require(caseIndex >= 0, caseMarker + " exists after " + methodMarker);
        int nextIndex = code.indexOf(nextMarker, caseIndex + caseMarker.length());
        require(nextIndex >= 0, nextMarker + " follows " + caseMarker);
        String caseBody = code.substring(caseIndex, nextIndex);
        require(caseBody.contains("break;"), "non-fallthrough break for " + caseMarker);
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
