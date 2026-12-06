package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Proves reflected Java primitive numeric constructors can be selected from
 * lowered numeric literals and receive the right JVM primitive coercion.
 */
public final class QinJvmAtomicLongNumericConstructorSmokeTestMain {
    private QinJvmAtomicLongNumericConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "AtomicLongNumericConstructorService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(method()));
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
                List.of(service));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass(service.binaryName()).getDeclaredConstructor().newInstance();
        Object result = instance.getClass().getDeclaredMethod("atomicLong").invoke(instance);
        if (!(result instanceof AtomicLong atomicLong) || atomicLong.get() != 1L) {
            throw new IllegalStateException("Unexpected AtomicLong constructor result: " + result);
        }
        System.out.println("QinJvmAtomicLongNumericConstructorSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(
                new QinIrJavaNewExpression(
                        "AtomicLong",
                        "java.util.concurrent.atomic.AtomicLong",
                        List.of(new QinIrNumberLiteral(1.0)))));
        return new QinIrMethodDeclaration(
                "atomicLong",
                QinIrTypeRef.classType("java.util.concurrent.atomic.AtomicLong"),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
