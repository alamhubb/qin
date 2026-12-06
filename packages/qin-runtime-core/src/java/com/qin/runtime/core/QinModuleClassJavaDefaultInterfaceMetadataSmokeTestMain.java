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
 * Proves module-class declaration compilation preserves Java interface metadata
 * for real nested Java default interfaces.
 */
public final class QinModuleClassJavaDefaultInterfaceMetadataSmokeTestMain {
    private QinModuleClassJavaDefaultInterfaceMetadataSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-java-default-interface-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                export class com_probe_Owner$RuntimeImpl {
                  callStaticRule(ruleName: string, variantKey: any): boolean {
                    return true
                  }
                }
                com_probe_Owner$RuntimeImpl.__qin_java_interfaces = ["com.qin.runtime.core.QinModuleClassJavaDefaultInterfaceMetadataSmokeTestMain$StaticRuntimeContract"]
                export const result = new com_probe_Owner$RuntimeImpl()
                """, StandardCharsets.UTF_8);

        QinCfaModuleClassCompileResult compiled = new QinSlimeCfaCompiler().compileModuleClasses(
                QinCfaCompileRequest.forJvm(entry, root, "probe.QinModuleClassJavaDefaultInterfaceMetadataSmoke"));
        Loader loader = new Loader(QinModuleClassJavaDefaultInterfaceMetadataSmokeTestMain.class.getClassLoader());
        defineDeclarations(loader, compiled);
        Class<?> impl = loader.definedClass("com_probe_Owner$RuntimeImpl");
        if (impl == null) {
            throw new IllegalStateException("Generated-style RuntimeImpl declaration class was not defined.");
        }
        if (!StaticRuntimeContract.class.isAssignableFrom(impl)) {
            throw new IllegalStateException("Generated-style RuntimeImpl did not implement the Java nested interface.");
        }
        StaticRuntimeContract runtime = (StaticRuntimeContract) impl.getDeclaredConstructor().newInstance();
        if (!runtime.callStaticRule("ShiftExpression", null)) {
            throw new IllegalStateException("Module-class interface dispatch reached the Java default method.");
        }
        System.out.println("QinModuleClassJavaDefaultInterfaceMetadataSmokeTestMain OK");
    }

    public interface StaticRuntimeContract {
        default boolean callStaticRule(String ruleName, Object variantKey) {
            return false;
        }
    }

    private static void defineDeclarations(Loader loader, QinCfaModuleClassCompileResult compiled) {
        Map<String, QinIrClassDeclaration> declarationIndex = new LinkedHashMap<>();
        for (QinCfaModuleClassFile moduleClassFile : compiled.moduleClasses()) {
            for (QinIrClassDeclaration declaration : moduleClassFile.loweredProgram().classDeclarations()) {
                declarationIndex.put(declaration.binaryName(), declaration);
            }
        }
        for (QinCfaModuleClassFile moduleClassFile : compiled.moduleClasses()) {
            Map<String, byte[]> declarationBytes = new QinJvmDeclarationClassEmitter()
                    .compileAllClasses(moduleClassFile.loweredProgram(), declarationIndex);
            for (Map.Entry<String, byte[]> entry : declarationBytes.entrySet()) {
                loader.define(entry.getKey(), entry.getValue());
            }
        }
    }

    private static final class Loader extends ClassLoader {
        private final Map<String, Class<?>> defined = new LinkedHashMap<>();

        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            Class<?> existing = defined.get(binaryName);
            if (existing != null) {
                return existing;
            }
            Class<?> type = defineClass(binaryName, bytes, 0, bytes.length);
            defined.put(binaryName, type);
            return type;
        }

        private Class<?> definedClass(String binaryName) {
            return defined.get(binaryName);
        }
    }
}
