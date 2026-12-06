package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves declaration method invocation can pad omitted JS-style trailing
 * arguments with null on the JVM emitter path.
 */
public final class QinJvmOptionalTailArgumentSmokeTestMain {
    private QinJvmOptionalTailArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "OptionalTailArgumentWriter",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "write",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(
                                        new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                                        new QinIrParameter("offset", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                                        new QinIrParameter("length", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                                List.of(),
                                new QinIrThisExpression()),
                        new QinIrMethodDeclaration(
                                "use",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrThisExpression(),
                                        "write",
                                        List.of(new QinIrStringLiteral("ok"))))));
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
        Object result = defined.getDeclaredMethod("use").invoke(instance);
        if (result != instance) {
            throw new IllegalStateException("Unexpected optional-tail invocation result: " + result);
        }
        System.out.println("QinJvmOptionalTailArgumentSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
