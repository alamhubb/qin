package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated static overload implementations own return-type inference
 * when the source-visible method name has only an Object[] dispatcher wrapper.
 */
public final class QinJvmStaticGeneratedOverloadReturnTypeSmokeTestMain {
    private QinJvmStaticGeneratedOverloadReturnTypeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrJavaNewExpression newPath = new QinIrJavaNewExpression(
                "PathAnalysis",
                "probe.PathAnalysis",
                List.of());
        QinIrClassDeclaration reason = new QinIrClassDeclaration(
                "probe",
                "Reason",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "MISSING",
                        QinIrTypeRef.classType("probe.Reason"),
                        List.of(),
                        new QinIrJavaNewExpression("Reason", "probe.Reason", List.of()),
                        true)),
                List.of(),
                List.of(),
                false,
                false);
        QinIrClassDeclaration pathAnalysis = new QinIrClassDeclaration(
                "probe",
                "PathAnalysis",
                null,
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "dynamicResult",
                                QinIrTypeRef.classType("probe.PathAnalysis"),
                                List.of(new QinIrParameter(
                                        "__qin_args",
                                        QinIrTypeRef.classType("java.lang.Object[]"),
                                        List.of())),
                                List.of(),
                                newPath,
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "__qin_overload_dynamicResult_0_0",
                                QinIrTypeRef.classType("probe.PathAnalysis"),
                                List.of(),
                                List.of(),
                                newPath,
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "__qin_overload_dynamicResult_1_1",
                                QinIrTypeRef.classType("probe.PathAnalysis"),
                                List.of(new QinIrParameter(
                                        "reason",
                                        QinIrTypeRef.classType("probe.Reason"),
                                        List.of())),
                                List.of(),
                                newPath,
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "empty",
                                QinIrTypeRef.classType("probe.PathAnalysis"),
                                List.of(),
                                List.of(),
                                newPath,
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "run",
                                QinIrTypeRef.classType("probe.PathAnalysis"),
                                List.of(new QinIrParameter("flag", QinIrTypeRef.booleanType(), List.of())),
                                List.of(),
                                new QinIrBuiltinCallExpression(
                                        "Global",
                                        "__qin_conditional__",
                                        List.of(
                                                new QinIrIdentifierReference("flag"),
                                                new QinIrStaticMethodCallExpression(
                                                        "PathAnalysis",
                                                        "probe.PathAnalysis",
                                                        "dynamicResult",
                                                        List.of(new QinIrPropertyAccessExpression(
                                                                new QinIrJavaClassLiteralExpression(
                                                                        "probe.Reason",
                                                                        "probe.Reason"),
                                                                "MISSING"))),
                                                new QinIrStaticMethodCallExpression(
                                                        "PathAnalysis",
                                                        "probe.PathAnalysis",
                                                        "empty",
                                                        List.of()))),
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
                List.of(reason, pathAnalysis));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmStaticGeneratedOverloadReturnTypeSmokeTestMain.class.getClassLoader());
        loader.define("probe.Reason", bytes.get("probe.Reason"));
        Class<?> pathClass = loader.define("probe.PathAnalysis", bytes.get("probe.PathAnalysis"));
        Object result = pathClass.getMethod("run", boolean.class).invoke(null, true);
        if (!pathClass.isInstance(result)) {
            throw new IllegalStateException("Expected generated overload conditional result to be PathAnalysis");
        }

        System.out.println("QinJvmStaticGeneratedOverloadReturnTypeSmokeTestMain OK");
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
