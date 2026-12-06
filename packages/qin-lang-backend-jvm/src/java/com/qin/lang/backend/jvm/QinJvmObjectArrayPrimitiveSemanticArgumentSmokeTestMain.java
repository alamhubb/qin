package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFunctionLiteral;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves Object[] with primitive semantic element metadata is emitted as a JVM
 * reference array, not as an unassignable primitive array descriptor.
 */
public final class QinJvmObjectArrayPrimitiveSemanticArgumentSmokeTestMain {
    private QinJvmObjectArrayPrimitiveSemanticArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrTypeRef semanticNumberArray =
                QinIrTypeRef.classType("java.lang.Object[]", List.of(QinIrTypeRef.doubleType()));
        QinIrClassDeclaration target = new QinIrClassDeclaration(
                "probe",
                "Target",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "accept",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter("values", semanticNumberArray, List.of())),
                        List.of(),
                        new QinIrNullLiteral(),
                        null,
                        true)));
        QinIrClassDeclaration caller = new QinIrClassDeclaration(
                "probe",
                "Caller",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "literal",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(
                                        new QinIrParameter("left", QinIrTypeRef.doubleType(), List.of()),
                                        new QinIrParameter("right", QinIrTypeRef.doubleType(), List.of())),
                                List.of(),
                                new QinIrStaticMethodCallExpression(
                                        "Target",
                                        "probe.Target",
                                        "accept",
                                        List.of(new QinIrArrayLiteral(List.of(
                                                new QinIrIdentifierReference("left"),
                                                new QinIrIdentifierReference("right"))))),
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "emptyFactory",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                new QinIrStaticMethodCallExpression(
                                        "Target",
                                        "probe.Target",
                                        "accept",
                                        List.of(new QinIrInstanceMethodCallExpression(
                                                new QinIrIdentifierReference("Array"),
                                                "from",
                                                List.of(
                                                        new QinIrObjectLiteral(List.of(new QinIrObjectProperty(
                                                                "length",
                                                                new QinIrNumberLiteral(0.0d)))),
                                                        new QinIrFunctionLiteral(new QinIrNumberLiteral(0.0d)))))),
                                null,
                                true)));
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
                List.of(target, caller));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(bytes);
        Class<?> callerClass = loader.loadClass("probe.Caller");
        callerClass.getMethod("literal", double.class, double.class).invoke(null, 1.0d, 2.0d);
        callerClass.getMethod("emptyFactory").invoke(null);
        System.out.println("QinJvmObjectArrayPrimitiveSemanticArgumentSmokeTestMain OK");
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
