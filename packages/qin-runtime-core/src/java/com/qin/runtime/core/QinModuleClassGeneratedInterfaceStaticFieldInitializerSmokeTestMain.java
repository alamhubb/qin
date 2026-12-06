package com.qin.runtime.core;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.pipeline.cfa.QinCfaCompileRequest;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassCompileResult;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassFile;
import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Proves generated parser module-class declaration compilation initializes
 * Java-interface static fields such as SubhutiLookaheadPlan.NO_MATCH.
 */
public final class QinModuleClassGeneratedInterfaceStaticFieldInitializerSmokeTestMain {
    private static final String LOOKAHEAD_PLAN = "com_subhuti_parser_SubhutiLookaheadPlan";

    private QinModuleClassGeneratedInterfaceStaticFieldInitializerSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path parserRoot = Path.of("packages", "qin-language", "generated", "qin-parser-ts")
                .toAbsolutePath()
                .normalize();
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-generated-interface-static-field-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_parser_SubhutiLookaheadPlan as LookaheadPlan } from "../../../com/subhuti/parser/SubhutiLookaheadPlan.ts";

                LookaheadPlan;
                """, StandardCharsets.UTF_8);

        String previousDynamicMode = System.getProperty("qin.dynamicSemanticMode");
        String previousParallelism = System.getProperty("qin.moduleClass.parallelism");
        Map<String, byte[]> declarationBytes;
        try {
            System.setProperty("qin.dynamicSemanticMode", "error");
            System.setProperty("qin.moduleClass.parallelism", "1");
            QinCfaModuleClassCompileResult compiled = new QinSlimeCfaCompiler().compileModuleClasses(
                    QinCfaCompileRequest.forJvm(entry, parserRoot,
                            "probe.QinModuleClassGeneratedInterfaceStaticFieldInitializerSmoke"));
            declarationBytes = collectDeclarationBytes(compiled);
        } finally {
            restoreProperty("qin.dynamicSemanticMode", previousDynamicMode);
            restoreProperty("qin.moduleClass.parallelism", previousParallelism);
        }

        ByteArrayClassLoader loader = new ByteArrayClassLoader(declarationBytes);
        Class<?> planClass = loader.loadClass(LOOKAHEAD_PLAN);
        if (!planClass.isInterface()) {
            throw new IllegalStateException("LookaheadPlan did not compile as a JVM interface.");
        }
        Object value = planClass.getField("__qin_field_NO_MATCH").get(null);
        if (!(value instanceof Double number) || number.doubleValue() != -2.0d) {
            throw new IllegalStateException("Unexpected NO_MATCH field value: " + value);
        }

        System.out.println("QinModuleClassGeneratedInterfaceStaticFieldInitializerSmokeTestMain OK");
    }

    private static Map<String, byte[]> collectDeclarationBytes(QinCfaModuleClassCompileResult compiled) {
        Map<String, QinIrClassDeclaration> declarationIndex = new LinkedHashMap<>();
        for (QinCfaModuleClassFile moduleClassFile : compiled.moduleClasses()) {
            for (QinIrClassDeclaration declaration : moduleClassFile.loweredProgram().classDeclarations()) {
                declarationIndex.putIfAbsent(declaration.binaryName(), declaration);
                declarationIndex.putIfAbsent(declaration.simpleName(), declaration);
            }
        }
        Map<String, byte[]> result = new LinkedHashMap<>();
        for (QinCfaModuleClassFile moduleClassFile : compiled.moduleClasses()) {
            if (moduleClassFile.loweredProgram().classDeclarations().isEmpty()) {
                continue;
            }
            result.putAll(new QinJvmDeclarationClassEmitter()
                    .compileAllClasses(moduleClassFile.loweredProgram(), declarationIndex));
        }
        return result;
    }

    private static void restoreProperty(String name, String value) {
        if (value == null) {
            System.clearProperty(name);
        } else {
            System.setProperty(name, value);
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
