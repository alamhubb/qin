package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Proves reflected primitive returns such as Stream.count(): long are boxed
 * when Qin IR represents the result as a JVM object value.
 */
public final class QinJvmReflectedPrimitiveReturnBoxingSmokeTestMain {
    private QinJvmReflectedPrimitiveReturnBoxingSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ReflectedPrimitiveReturnBoxingService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "count",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "stream",
                                QinIrTypeRef.classType("java.util.stream.Stream"),
                                List.of())),
                        List.of(),
                        null,
                        List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("stream"),
                                "java.util.stream.Stream",
                                "count",
                                List.of()))),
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
        Class<?> defined = new ByteArrayClassLoader().define(
                declaration.binaryName(),
                compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("count", Stream.class).invoke(instance, Stream.of("a", "b"));
        if (!(result instanceof Long value) || value.longValue() != 2L) {
            throw new IllegalStateException("Expected boxed Long(2), got: " + result);
        }
        System.out.println("QinJvmReflectedPrimitiveReturnBoxingSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
