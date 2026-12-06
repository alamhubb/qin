package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves numeric bitwise operators lower to JVM int operations, not JS helpers.
 */
public final class QinJvmNumericBitwiseStaticSmokeTestMain {
    private QinJvmNumericBitwiseStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrMethodDeclaration truncate = new QinIrMethodDeclaration(
                "truncate",
                QinIrTypeRef.doubleType(),
                List.of(new QinIrParameter("value", QinIrTypeRef.doubleType(), List.of())),
                List.of(),
                new QinIrBuiltinCallExpression(
                        "Global",
                        "__qin_binary__",
                        List.of(
                                new QinIrStringLiteral("|"),
                                new QinIrIdentifierReference("value"),
                                new QinIrNumberLiteral(0.0d))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "NumericBitwiseStaticProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(truncate));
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
        Object result = defined.getDeclaredMethod("truncate", double.class).invoke(instance, 7.8d);
        if (!(result instanceof Double value) || Double.compare(value, 7.0d) != 0) {
            throw new IllegalStateException("Unexpected bitwise result: " + result);
        }
        System.out.println("QinJvmNumericBitwiseStaticSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
