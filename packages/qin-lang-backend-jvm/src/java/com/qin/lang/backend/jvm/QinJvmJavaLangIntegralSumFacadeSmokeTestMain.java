package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves generated Java integral facade sum helpers compile as static numeric
 * JVM operations even though their SDK source is JavaScript-shaped.
 */
public final class QinJvmJavaLangIntegralSumFacadeSmokeTestMain {
    private QinJvmJavaLangIntegralSumFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrMethodDeclaration sum = new QinIrMethodDeclaration(
                "sum",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(
                        new QinIrParameter("a", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                        new QinIrParameter("b", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                new QinIrBuiltinCallExpression(
                        "Global",
                        "__qin_binary__",
                        List.of(
                                new QinIrStringLiteral("+"),
                                new QinIrIdentifierReference("a"),
                                new QinIrIdentifierReference("b"))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "__QinJavaLangIntegerRuntime",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(sum, new QinIrMethodDeclaration(
                        "compare",
                        QinIrTypeRef.booleanType(),
                        List.of(
                                new QinIrParameter("a", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                                new QinIrParameter("b", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                        List.of(),
                        new QinIrBuiltinCallExpression(
                                "Global",
                                "__qin_binary__",
                                List.of(
                                        new QinIrStringLiteral("==="),
                                        new QinIrIdentifierReference("a"),
                                        new QinIrIdentifierReference("b"))))));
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
        Object result = defined.getDeclaredMethod("sum", Object.class, Object.class).invoke(instance, 2, 3.0d);
        if (!(result instanceof Double value) || Double.compare(value, 5.0d) != 0) {
            throw new IllegalStateException("Unexpected integral sum facade result: " + result);
        }
        Object same = defined.getDeclaredMethod("compare", Object.class, Object.class).invoke(instance, 3, 3.0d);
        if (!Boolean.TRUE.equals(same)) {
            throw new IllegalStateException("Unexpected integral compare facade result: " + same);
        }
        System.out.println("QinJvmJavaLangIntegralSumFacadeSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
