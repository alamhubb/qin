package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated Java SDK map facade factories such as
 * __QinJavaUtilHashMap.copyOf lower to the real JDK static owner Map.copyOf.
 */
public final class QinJvmHashMapCopyOfStaticFactorySmokeTestMain {
    private QinJvmHashMapCopyOfStaticFactorySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "HashMapCopyOfStaticFactoryService",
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
        Object result = instance.getClass().getDeclaredMethod("copy").invoke(instance);
        if (!(result instanceof Map<?, ?> map) || !map.isEmpty()) {
            throw new IllegalStateException("Unexpected HashMap.copyOf result: " + result);
        }
        System.out.println("QinJvmHashMapCopyOfStaticFactorySmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "facts",
                        new QinIrJavaNewExpression(
                                "HashMap",
                                "java.util.HashMap",
                                List.of())),
                new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                        new QinIrJavaClassLiteralExpression("__QinJavaUtilHashMap", "java.util.HashMap"),
                        "copyOf",
                        List.of(new QinIrIdentifierReference("facts")))));
        return new QinIrMethodDeclaration(
                "copy",
                QinIrTypeRef.classType("java.util.Map"),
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
