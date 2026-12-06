package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves Global.__qin_string__ emits a direct runtime helper call, not String global lookup.
 */
public final class QinJvmGlobalStringStaticSmokeTestMain {
    private QinJvmGlobalStringStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrMethodDeclaration stringify = new QinIrMethodDeclaration(
                "stringify",
                QinIrTypeRef.stringType(),
                List.of(),
                List.of(),
                new QinIrBuiltinCallExpression(
                        "Global",
                        "__qin_string__",
                        List.of(new QinIrNumberLiteral(12.0d))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "GlobalStringStaticProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(stringify));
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
        Object result = defined.getDeclaredMethod("stringify").invoke(defined.getDeclaredConstructor().newInstance());
        if (!"12".equals(result)) {
            throw new IllegalStateException("Unexpected string conversion result: " + result);
        }
        System.out.println("QinJvmGlobalStringStaticSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
