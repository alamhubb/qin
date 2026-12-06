package com.qin.runtime.core;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.pipeline.cfa.QinCfaCompileRequest;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassCompileResult;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassFile;
import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Proves generated Slime static-runtime classes receive overload bridges for
 * the generated StaticGrammarRuntime interface without dynamic JVM calls.
 */
public final class QinModuleClassGeneratedSlimeBinaryRuntimeInterfaceSmokeTestMain {
    private QinModuleClassGeneratedSlimeBinaryRuntimeInterfaceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path parserRoot = Path.of("packages", "qin-language", "generated", "qin-parser-ts")
                .toAbsolutePath()
                .normalize();
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-generated-slime-binary-runtime-interface-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_slime_parser_expressions_SlimeBinaryExpressionParser$BinaryStaticRuntime as BinaryStaticRuntime } from "../../../com/slime/parser/expressions/SlimeBinaryExpressionParser.ts";
                import { com_slime_parser_literal_SlimeLiteralParser$LiteralStaticRuntime as LiteralStaticRuntime } from "../../../com/slime/parser/literal/SlimeLiteralParser.ts";

                BinaryStaticRuntime;
                LiteralStaticRuntime;
                """, StandardCharsets.UTF_8);

        String previousDynamicMode = System.getProperty("qin.dynamicSemanticMode");
        Map<String, byte[]> declarationBytes;
        try {
            System.setProperty("qin.dynamicSemanticMode", "error");
            QinCfaModuleClassCompileResult compiled = new QinSlimeCfaCompiler().compileModuleClasses(
                    QinCfaCompileRequest.forJvm(entry, parserRoot,
                            "probe.QinModuleClassGeneratedSlimeBinaryRuntimeInterfaceSmoke"));
            declarationBytes = collectDeclarationBytes(compiled);
        } finally {
            if (previousDynamicMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousDynamicMode);
            }
        }
        byte[] runtimeBytes = declarationBytes.get(
                "com_slime_parser_expressions_SlimeBinaryExpressionParser$BinaryStaticRuntime");
        byte[] literalRuntimeBytes = declarationBytes.get(
                "com_slime_parser_literal_SlimeLiteralParser$LiteralStaticRuntime");
        byte[] interfaceBytes = declarationBytes.get(
                "com_subhuti_parser_SubhutiParser$StaticGrammarRuntime");
        if (runtimeBytes == null || runtimeBytes.length == 0) {
            throw new IllegalStateException("BinaryStaticRuntime declaration class bytes were not emitted.");
        }
        if (literalRuntimeBytes == null || literalRuntimeBytes.length == 0) {
            throw new IllegalStateException("LiteralStaticRuntime declaration class bytes were not emitted.");
        }
        if (interfaceBytes == null || interfaceBytes.length == 0) {
            throw new IllegalStateException("Generated StaticGrammarRuntime interface bytes were not emitted.");
        }

        ClassModel runtimeModel = ClassFile.of().parse(runtimeBytes);
        ClassModel literalRuntimeModel = ClassFile.of().parse(literalRuntimeBytes);
        ClassModel interfaceModel = ClassFile.of().parse(interfaceBytes);
        if (!interfaceModel.flags().has(java.lang.reflect.AccessFlag.INTERFACE)) {
            throw new IllegalStateException("Generated StaticGrammarRuntime did not compile as a JVM interface.");
        }
        requireStaticGrammarRuntime(runtimeModel, "BinaryStaticRuntime");
        requireStaticGrammarRuntime(literalRuntimeModel, "LiteralStaticRuntime");
        requireMethod(
                runtimeModel,
                "__qin_overload_canStartStaticRule_3_1",
                "(Ljava/lang/String;Ljava/lang/Object;D)Z");
        requireMethod(
                literalRuntimeModel,
                "__qin_overload_canStartStaticRule_3_1",
                "(Ljava/lang/String;Ljava/lang/Object;D)Z");
        System.out.println("QinModuleClassGeneratedSlimeBinaryRuntimeInterfaceSmokeTestMain OK");
    }

    private static void requireStaticGrammarRuntime(ClassModel runtimeModel, String label) {
        if (runtimeModel.interfaces().stream()
                .noneMatch(candidate -> "com_subhuti_parser_SubhutiParser$StaticGrammarRuntime"
                        .equals(candidate.asInternalName().replace('/', '.')))) {
            throw new IllegalStateException(label
                    + " classfile does not implement generated StaticGrammarRuntime.");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalStateException("Missing static runtime label.");
        }
    }

    private static Map<String, byte[]> collectDeclarationBytes(QinCfaModuleClassCompileResult compiled) {
        Map<String, QinIrClassDeclaration> declarationIndex = new LinkedHashMap<>();
        for (QinCfaModuleClassFile moduleClassFile : compiled.moduleClasses()) {
            for (QinIrClassDeclaration declaration : moduleClassFile.loweredProgram().classDeclarations()) {
                declarationIndex.put(declaration.binaryName(), declaration);
            }
        }
        Map<String, byte[]> result = new LinkedHashMap<>();
        for (QinCfaModuleClassFile moduleClassFile : compiled.moduleClasses()) {
            if (moduleClassFile.loweredProgram().classDeclarations().isEmpty()) {
                continue;
            }
            if (!containsTargetDeclaration(moduleClassFile)) {
                continue;
            }
            Map<String, byte[]> declarationBytes = new QinJvmDeclarationClassEmitter()
                    .compileAllClasses(moduleClassFile.loweredProgram(), declarationIndex);
            for (Map.Entry<String, byte[]> entry : declarationBytes.entrySet()) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    private static boolean containsTargetDeclaration(QinCfaModuleClassFile moduleClassFile) {
        for (QinIrClassDeclaration declaration : moduleClassFile.loweredProgram().classDeclarations()) {
            String binaryName = declaration.binaryName();
            if ("com_slime_parser_expressions_SlimeBinaryExpressionParser$BinaryStaticRuntime".equals(binaryName)
                    || "com_slime_parser_literal_SlimeLiteralParser$LiteralStaticRuntime".equals(binaryName)
                    || "com_subhuti_parser_SubhutiParser$StaticGrammarRuntime".equals(binaryName)) {
                return true;
            }
        }
        return false;
    }

    private static void requireMethod(ClassModel classModel, String methodName, String expectedDescriptor) {
        MethodModel method = classModel.methods().stream()
                .filter(candidate -> candidate.methodName().stringValue().equals(methodName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing method: " + methodName));
        String actualDescriptor = method.methodType().stringValue();
        if (!expectedDescriptor.equals(actualDescriptor)) {
            throw new IllegalStateException("Unexpected method descriptor for "
                    + methodName
                    + ": "
                    + actualDescriptor);
        }
    }
}
