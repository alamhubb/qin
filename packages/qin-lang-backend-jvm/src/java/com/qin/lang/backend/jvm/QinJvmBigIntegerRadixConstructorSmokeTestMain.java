package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * Proves generated numeric literals can select Java constructors whose formal
 * parameter is int, for example BigInteger(String, int).
 */
public final class QinJvmBigIntegerRadixConstructorSmokeTestMain {
    private QinJvmBigIntegerRadixConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                "BigInteger",
                "java.math.BigInteger",
                List.of(new QinIrStringLiteral("ff"), new QinIrNumberLiteral(16)))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "BigIntegerRadixConstructorService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "value",
                        QinIrTypeRef.classType("java.math.BigInteger"),
                        List.of(),
                        List.of(),
                        null,
                        body,
                        List.of(),
                        null,
                        false)));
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

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("value").invoke(instance);
        if (!BigInteger.valueOf(255).equals(result)) {
            throw new IllegalStateException("Unexpected BigInteger result: " + result);
        }
        System.out.println("QinJvmBigIntegerRadixConstructorSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
