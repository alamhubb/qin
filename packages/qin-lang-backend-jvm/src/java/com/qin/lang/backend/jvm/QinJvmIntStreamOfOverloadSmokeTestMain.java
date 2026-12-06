package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Proves reflected static overload resolution prefers the exact fixed-arity
 * overload over a same-arity varargs overload such as IntStream.of(int...).
 */
public final class QinJvmIntStreamOfOverloadSmokeTestMain {
    private QinJvmIntStreamOfOverloadSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrStaticMethodCallExpression(
                "IntStream",
                "java.util.stream.IntStream",
                "of",
                List.of(new QinIrNumberLiteral(7)))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "IntStreamOfOverloadService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "stream",
                        QinIrTypeRef.classType("java.util.stream.IntStream"),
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
        Object result = defined.getDeclaredMethod("stream").invoke(instance);
        if (!(result instanceof IntStream stream)) {
            throw new IllegalStateException("Expected IntStream result, got: "
                    + (result == null ? "null" : result.getClass().getName()));
        }
        int sum = stream.sum();
        if (sum != 7) {
            throw new IllegalStateException("Unexpected IntStream.of result: " + sum);
        }
        System.out.println("QinJvmIntStreamOfOverloadSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
