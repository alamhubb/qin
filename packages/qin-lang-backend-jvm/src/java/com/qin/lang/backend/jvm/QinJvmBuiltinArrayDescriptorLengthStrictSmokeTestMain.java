package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves registered builtin JVM array descriptors preserve static array type
 * for local inference, so a following .length lowers to arraylength.
 */
public final class QinJvmBuiltinArrayDescriptorLengthStrictSmokeTestMain {
    private QinJvmBuiltinArrayDescriptorLengthStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinIrProgram(
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(),
                    List.of(new QinIrClassDeclaration(
                            null,
                            "BuiltinArrayDescriptorLengthProbe",
                            null,
                            List.of(),
                            List.of(),
                            List.of(new QinIrMethodDeclaration(
                                    "run",
                                    QinIrTypeRef.intType(),
                                    List.of(),
                                    List.<QinIrAnnotation>of(),
                                    null,
                                    List.of(
                                            new QinIrLocalDeclarationStatement(
                                                    "bytes",
                                                    new QinIrBuiltinCallExpression(
                                                            "Global",
                                                            "__qin_java_io_bytes__",
                                                            List.of(new QinIrStringLiteral("ab")))),
                                            new QinIrReturnStatement(new QinIrPropertyAccessExpression(
                                                    new QinIrIdentifierReference("bytes"),
                                                    "length"))),
                                    List.of(),
                                    null,
                                    true)),
                            List.of())));

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("BuiltinArrayDescriptorLengthProbe");
            Object result = probeClass.getDeclaredMethod("run").invoke(null);
            if (!(result instanceof Number number) || number.intValue() != 2) {
                throw new IllegalStateException("Unexpected builtin array length result: " + result);
            }
            System.out.println("QinJvmBuiltinArrayDescriptorLengthStrictSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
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
