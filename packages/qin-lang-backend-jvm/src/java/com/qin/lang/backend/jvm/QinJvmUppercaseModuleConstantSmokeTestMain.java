package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves same-module uppercase constants are emitted statically instead of
 * falling through to a dynamic global lookup while compiling declaration classes.
 */
public final class QinJvmUppercaseModuleConstantSmokeTestMain {
    private QinJvmUppercaseModuleConstantSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                    null,
                    "UppercaseModuleConstantProbe",
                    QinIrTypeRef.classType("java.lang.Object"),
                    List.of(),
                    List.of(),
                    List.of(new QinIrMethodDeclaration(
                            "version",
                            QinIrTypeRef.classType("java.lang.Object"),
                            List.of(),
                            List.of(),
                            new QinIrIdentifierReference("CSSTS_COMPILER_VERSION"))));
            QinIrProgram program = new QinIrProgram(
                    List.of(new QinIrConstDeclaration(
                            "CSSTS_COMPILER_VERSION",
                            new QinIrStringLiteral("2.1.1-commaToken-fix"))),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(declaration));

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader();
            Class<?> defined = loader.define("UppercaseModuleConstantProbe", compiled.get("UppercaseModuleConstantProbe"));
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("version").invoke(instance);
            if (!"2.1.1-commaToken-fix".equals(result)) {
                throw new IllegalStateException("Unexpected uppercase module constant result: " + result);
            }

            System.out.println("QinJvmUppercaseModuleConstantSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
