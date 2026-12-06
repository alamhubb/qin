package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves reflected Java primitive static fields keep their JVM field descriptor
 * while Qin-visible expression type remains boxed for object-friendly calls.
 */
public final class QinJvmJavaLongStaticFieldPropertyAccessSmokeTestMain {
    private QinJvmJavaLongStaticFieldPropertyAccessSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "JavaLongStaticFieldPropertyAccessService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        method(
                                "minFromClassLiteral",
                                new QinIrPropertyAccessExpression(
                                        new QinIrJavaClassLiteralExpression("Long", "java.lang.Long"),
                                        "MIN_VALUE")),
                        method(
                                "maxFromClassLiteral",
                                new QinIrPropertyAccessExpression(
                                        new QinIrJavaClassLiteralExpression("Long", "java.lang.Long"),
                                        "MAX_VALUE")),
                        method(
                                "minFromFacadeAlias",
                                new QinIrPropertyAccessExpression(
                                        new QinIrIdentifierReference("__QinJavaLangLong"),
                                        "MIN_VALUE")),
                        method(
                                "maxFromFacadeAlias",
                                new QinIrPropertyAccessExpression(
                                        new QinIrIdentifierReference("__QinJavaLangLong"),
                                        "MAX_VALUE"))));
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
        assertLong("minFromClassLiteral", Long.MIN_VALUE,
                instance.getClass().getDeclaredMethod("minFromClassLiteral").invoke(instance));
        assertLong("maxFromClassLiteral", Long.MAX_VALUE,
                instance.getClass().getDeclaredMethod("maxFromClassLiteral").invoke(instance));
        assertLong("minFromFacadeAlias", Long.MIN_VALUE,
                instance.getClass().getDeclaredMethod("minFromFacadeAlias").invoke(instance));
        assertLong("maxFromFacadeAlias", Long.MAX_VALUE,
                instance.getClass().getDeclaredMethod("maxFromFacadeAlias").invoke(instance));
        System.out.println("QinJvmJavaLongStaticFieldPropertyAccessSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method(String name, QinIrPropertyAccessExpression expression) {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(expression));
        return new QinIrMethodDeclaration(
                name,
                QinIrTypeRef.classType("java.lang.Long"),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static void assertLong(String methodName, long expected, Object result) {
        if (!(result instanceof Long value) || value.longValue() != expected) {
            throw new IllegalStateException(
                    "Unexpected " + methodName + " result: " + result + ", expected " + expected);
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
