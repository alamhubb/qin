package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrShortCircuitExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves boolean &&/|| short-circuit emission stays on typed JVM branches.
 */
public final class QinJvmBooleanShortCircuitStaticSmokeTestMain {
    private QinJvmBooleanShortCircuitStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrMethodDeclaration both = new QinIrMethodDeclaration(
                "both",
                QinIrTypeRef.booleanType(),
                List.of(
                        new QinIrParameter("left", QinIrTypeRef.booleanType(), List.of()),
                        new QinIrParameter("right", QinIrTypeRef.booleanType(), List.of())),
                List.of(),
                new QinIrShortCircuitExpression(
                        new QinIrIdentifierReference("left"),
                        "&&",
                        new QinIrIdentifierReference("right")));
        QinIrMethodDeclaration either = new QinIrMethodDeclaration(
                "either",
                QinIrTypeRef.booleanType(),
                List.of(
                        new QinIrParameter("left", QinIrTypeRef.booleanType(), List.of()),
                        new QinIrParameter("right", QinIrTypeRef.booleanType(), List.of())),
                List.of(),
                new QinIrShortCircuitExpression(
                        new QinIrIdentifierReference("left"),
                        "||",
                        new QinIrIdentifierReference("right")));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "BooleanShortCircuitStaticProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(both, either));
        byte[] classBytes = new QinJvmDeclarationClassEmitter().compileSingleClass(
                new QinIrProgram(
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(declaration)),
                declaration.binaryName());
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object bothTrue = defined.getDeclaredMethod("both", boolean.class, boolean.class)
                .invoke(instance, true, true);
        Object bothFalse = defined.getDeclaredMethod("both", boolean.class, boolean.class)
                .invoke(instance, true, false);
        Object eitherTrue = defined.getDeclaredMethod("either", boolean.class, boolean.class)
                .invoke(instance, false, true);
        Object eitherFalse = defined.getDeclaredMethod("either", boolean.class, boolean.class)
                .invoke(instance, false, false);
        if (!Boolean.TRUE.equals(bothTrue)
                || !Boolean.FALSE.equals(bothFalse)
                || !Boolean.TRUE.equals(eitherTrue)
                || !Boolean.FALSE.equals(eitherFalse)) {
            throw new IllegalStateException(
                    "Unexpected boolean short-circuit results: "
                            + bothTrue + ", " + bothFalse + ", " + eitherTrue + ", " + eitherFalse);
        }
        System.out.println("QinJvmBooleanShortCircuitStaticSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
