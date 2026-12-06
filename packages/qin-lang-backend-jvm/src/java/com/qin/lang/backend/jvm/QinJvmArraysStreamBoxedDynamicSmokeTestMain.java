package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves Arrays.stream(dynamic).boxed() stays on the Qin Java stream facade
 * instead of requiring java.util.stream.Stream to expose primitive boxed().
 */
public final class QinJvmArraysStreamBoxedDynamicSmokeTestMain {
    private QinJvmArraysStreamBoxedDynamicSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ArraysStreamBoxedDynamicService",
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
        Object result = instance.getClass().getDeclaredMethod("countBoxed", Object.class)
                .invoke(instance, List.of(1, 2, 3));
        if (!(result instanceof Long value) || value != 3L) {
            throw new IllegalStateException("Unexpected boxed stream count result: " + result);
        }
        System.out.println("QinJvmArraysStreamBoxedDynamicSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrInstanceMethodCallExpression stream = new QinIrInstanceMethodCallExpression(
                new QinIrJavaClassLiteralExpression("__QinJavaUtilArrays", "java.util.Arrays"),
                "stream",
                List.of(new QinIrIdentifierReference("items")));
        QinIrInstanceMethodCallExpression boxed = new QinIrInstanceMethodCallExpression(
                stream,
                "boxed",
                List.of());
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                boxed,
                "count",
                List.of())));
        return new QinIrMethodDeclaration(
                "countBoxed",
                QinIrTypeRef.classType("java.lang.Long"),
                List.of(new QinIrParameter("items", QinIrTypeRef.classType("java.lang.Object"), List.of())),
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
