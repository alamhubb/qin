package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves JVM declaration lowering performs ordinary int-to-double widening
 * before invoking a method whose declared parameter is double.
 */
public final class QinJvmIntToDoubleArgumentCoercionSmokeTestMain {
    private QinJvmIntToDoubleArgumentCoercionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "IntToDoubleArgumentService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "echoDouble",
                                QinIrTypeRef.doubleType(),
                                List.of(new QinIrParameter(
                                        "value",
                                        QinIrTypeRef.doubleType(),
                                        List.of())),
                                List.of(),
                                new QinIrIdentifierReference("value")),
                        new QinIrMethodDeclaration(
                                "call",
                                QinIrTypeRef.doubleType(),
                                List.of(new QinIrParameter(
                                        "value",
                                        QinIrTypeRef.intType(),
                                        List.of())),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrThisExpression(),
                                        "echoDouble",
                                        List.of(new QinIrIdentifierReference("value"))))));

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
                List.of(declaration));

        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, declaration.binaryName());
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("call", int.class).invoke(instance, 7);
        if (!Double.valueOf(7.0d).equals(result)) {
            throw new IllegalStateException("Unexpected int-to-double coercion result: " + result);
        }

        System.out.println("QinJvmIntToDoubleArgumentCoercionSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
