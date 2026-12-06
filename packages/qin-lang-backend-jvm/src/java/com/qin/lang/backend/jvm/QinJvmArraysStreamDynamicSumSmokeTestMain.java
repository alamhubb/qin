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
 * Proves Arrays.stream(dynamicNumberArray).sum() stays on a Qin-owned JVM
 * facade when the dynamic source array cannot be typed as a Java IntStream.
 */
public final class QinJvmArraysStreamDynamicSumSmokeTestMain {
    private QinJvmArraysStreamDynamicSumSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ArraysStreamDynamicSumService",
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
        Object result = instance.getClass().getDeclaredMethod("sum", Object.class)
                .invoke(instance, List.of(1, 2.0d, 3));
        if (!(result instanceof Double value) || value != 6.0d) {
            throw new IllegalStateException("Unexpected Arrays.stream sum result: " + result);
        }
        System.out.println("QinJvmArraysStreamDynamicSumSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrInstanceMethodCallExpression stream = new QinIrInstanceMethodCallExpression(
                new QinIrJavaClassLiteralExpression("__QinJavaUtilArrays", "java.util.Arrays"),
                "stream",
                List.of(new QinIrIdentifierReference("items")));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                stream,
                "sum",
                List.of())));
        return new QinIrMethodDeclaration(
                "sum",
                QinIrTypeRef.doubleType(),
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
