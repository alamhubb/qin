package com.qin.runtime.core;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.pipeline.cfa.QinCfaCompileRequest;
import com.qin.lang.pipeline.cfa.QinCfaCompileResult;
import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinGeneratedSlimeCstToAstBridgeStaticMethodSmokeTestMain {
    private QinGeneratedSlimeCstToAstBridgeStaticMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path bridge = args.length > 0
                ? Path.of(args[0]).toAbsolutePath().normalize()
                : qinRoot.resolve(".qin")
                .resolve("generated")
                .resolve("qin-parser")
                .resolve("ts-esm")
                .resolve("SlimeCstToAstBridge.ts");
        Path projectRoot = args.length > 1
                ? Path.of(args[1]).toAbsolutePath().normalize()
                : bridge.getParent();
        require(Files.isRegularFile(bridge), "generated SlimeCstToAstBridge.ts");

        QinCfaCompileResult result = new QinSlimeCfaCompiler().compile(
                QinCfaCompileRequest.forAnalysis(bridge, projectRoot));
        List<QinIrClassDeclaration> bridgeUtilsDeclarations = result.loweredProgram().classDeclarations().stream()
                .filter(declaration -> "SlimeCstToAstUtils".equals(declaration.simpleName())
                        || "SlimeCstToAstUtils".equals(declaration.binaryName()))
                .toList();
        if (bridgeUtilsDeclarations.isEmpty()) {
            throw new IllegalStateException(
                        "Missing SlimeCstToAstUtils declaration; classes=" + classSummary(result));
        }
        QinIrClassDeclaration bridgeUtils = bridgeUtilsDeclarations.stream()
                .filter(declaration -> declaration.methods().stream()
                        .anyMatch(method -> "createPrimaryExpressionAst".equals(method.name())))
                .findFirst()
                .orElse(bridgeUtilsDeclarations.get(0));
        QinIrMethodDeclaration method = bridgeUtils.methods().stream()
                .filter(candidate -> "createPrimaryExpressionAst".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Missing createPrimaryExpressionAst on " + bridgeUtils.binaryName()
                                + "; matchingClasses=" + bridgeUtilsDeclarations.stream()
                                .map(declaration -> declaration.binaryName() + ":" + methodSummary(declaration))
                                .toList()
                                + "; slimeClasses=" + slimeClassSummary(result)
                                + "; linkedExcerpt=" + linkedExcerpt(result)));
        require(method.staticMethod(), "createPrimaryExpressionAst is static");
        require(method.parameters().size() == 1, "createPrimaryExpressionAst arity");
        require("com.subhuti.struct.SubhutiCst".equals(method.parameters().get(0).type().binaryName())
                        || "com_subhuti_struct_SubhutiCst".equals(method.parameters().get(0).type().binaryName()),
                "createPrimaryExpressionAst SubhutiCst parameter type: "
                        + method.parameters().get(0).type());
        System.out.println("QinGeneratedSlimeCstToAstBridgeStaticMethodSmokeTestMain OK");
    }

    private static Path findQinRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isDirectory(current.resolve("packages").resolve("qin-runtime-core"))
                    && Files.isDirectory(current.resolve("packages").resolve("qin-parser"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Cannot locate qin root");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("Expected " + message);
        }
    }

    private static String classSummary(QinCfaCompileResult result) {
        return result.loweredProgram().classDeclarations().stream()
                .map(declaration -> declaration.binaryName() + "/" + declaration.simpleName()
                        + "#methods=" + declaration.methods().size())
                .limit(20)
                .toList()
                .toString();
    }

    private static String methodSummary(QinIrClassDeclaration declaration) {
        return declaration.methods().stream()
                .map(method -> (method.staticMethod() ? "static " : "")
                        + method.name()
                        + "/" + method.parameters().size())
                .limit(40)
                .toList()
                .toString();
    }

    private static String slimeClassSummary(QinCfaCompileResult result) {
        return result.loweredProgram().classDeclarations().stream()
                .filter(declaration -> declaration.binaryName().contains("SlimeCstToAst")
                        || declaration.simpleName().contains("SlimeCstToAst"))
                .map(declaration -> declaration.binaryName() + "/" + declaration.simpleName()
                        + ":" + methodSummary(declaration))
                .toList()
                .toString();
    }

    private static String linkedExcerpt(QinCfaCompileResult result) {
        String source = result.linkedSource().source();
        int index = source.indexOf("class SlimeCstToAstUtils");
        if (index < 0) {
            index = source.indexOf("SlimeCstToAstUtils");
        }
        if (index < 0) {
            return "<missing>";
        }
        int start = Math.max(0, index - 160);
        int end = Math.min(source.length(), index + 600);
        return source.substring(start, end).replace('\n', ' ').replace('\r', ' ');
    }
}
