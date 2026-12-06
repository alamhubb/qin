package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated static method matching follows JVM generic erasure when a
 * raw array element is widened to List<Object> but the callee declares List<T>.
 */
public final class QinJvmStaticErasedGenericArgumentSmokeTestMain {
    private QinJvmStaticErasedGenericArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrTypeRef listOfObject = QinIrTypeRef.classType(
                "java.util.List",
                List.of(QinIrTypeRef.classType("java.lang.Object")));
        QinIrTypeRef listOfNumber = QinIrTypeRef.classType(
                "java.util.List",
                List.of(QinIrTypeRef.doubleType()));
        QinIrClassDeclaration candidateSet = new QinIrClassDeclaration(
                "probe",
                "CandidateSet",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "from",
                                QinIrTypeRef.classType("probe.CandidateSet"),
                                List.of(new QinIrParameter("indexes", listOfNumber, List.of())),
                                List.of(),
                                new QinIrJavaNewExpression("CandidateSet", "probe.CandidateSet", List.of()),
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "run",
                                QinIrTypeRef.classType("probe.CandidateSet"),
                                List.of(new QinIrParameter(
                                        "values",
                                        QinIrTypeRef.classType("java.lang.Object[]", List.of(listOfObject)),
                                        List.of())),
                                List.of(),
                                new QinIrStaticMethodCallExpression(
                                        "CandidateSet",
                                        "probe.CandidateSet",
                                        "from",
                                        List.of(new QinIrElementAccessExpression(
                                                new QinIrIdentifierReference("values"),
                                                new QinIrNumberLiteral(0)))),
                                null,
                                true)),
                List.of(),
                false,
                false);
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
                List.of(candidateSet));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmStaticErasedGenericArgumentSmokeTestMain.class.getClassLoader());
        Class<?> candidateSetClass = loader.define("probe.CandidateSet", bytes.get("probe.CandidateSet"));
        Object result = candidateSetClass.getMethod("run", Object[].class).invoke(null, (Object) new Object[] {
                List.of(1.0)
        });
        if (!candidateSetClass.isInstance(result)) {
            throw new IllegalStateException("Expected erased generic static method call to return CandidateSet");
        }

        System.out.println("QinJvmStaticErasedGenericArgumentSmokeTestMain OK");
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
