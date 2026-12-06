package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.lang.reflect.Array;
import java.util.List;
import java.util.Map;

/**
 * Proves the Qin Java SDK facade for Arrays.copyOf keeps collection/array-like
 * behavior for generated `any` values while compiling to JVM .class.
 */
public final class QinJvmArraysCopyOfDynamicCollectionSmokeTestMain {
    private QinJvmArraysCopyOfDynamicCollectionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ArraysCopyOfDynamicCollectionService",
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
        Object result = instance.getClass().getDeclaredMethod("copy", Object.class)
                .invoke(instance, List.of("a", "b"));
        if (result == null || !result.getClass().isArray() || Array.getLength(result) != 4
                || !"a".equals(Array.get(result, 0))
                || !"b".equals(Array.get(result, 1))
                || Array.get(result, 2) != null
                || Array.get(result, 3) != null) {
            throw new IllegalStateException("Unexpected Arrays.copyOf result: " + result);
        }
        System.out.println("QinJvmArraysCopyOfDynamicCollectionSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                new QinIrJavaClassLiteralExpression("__QinJavaUtilArrays", "java.util.Arrays"),
                "copyOf",
                List.of(new QinIrIdentifierReference("items"), new QinIrNumberLiteral(4)))));
        return new QinIrMethodDeclaration(
                "copy",
                QinIrTypeRef.classType("java.lang.Object[]"),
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
