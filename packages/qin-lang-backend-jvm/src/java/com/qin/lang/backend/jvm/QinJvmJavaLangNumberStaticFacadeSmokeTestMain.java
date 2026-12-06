package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated static facade calls to java.lang.Number.doubleValue(value)
 * keep the Qin-visible helper semantics instead of looking for a JDK static.
 */
public final class QinJvmJavaLangNumberStaticFacadeSmokeTestMain {
    private QinJvmJavaLangNumberStaticFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "JavaLangNumberStaticFacadeService",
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
        Object result = instance.getClass().getDeclaredMethod("asDouble", Object.class)
                .invoke(instance, Integer.valueOf(7));
        if (!(result instanceof Double value) || value != 7.0d) {
            throw new IllegalStateException("Unexpected Number.doubleValue result: " + result);
        }
        System.out.println("QinJvmJavaLangNumberStaticFacadeSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrStaticMethodCallExpression doubleValue = new QinIrStaticMethodCallExpression(
                "__QinJavaLangNumber",
                "java.lang.Number",
                "doubleValue",
                List.of(new QinIrIdentifierReference("value")));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(doubleValue));
        return new QinIrMethodDeclaration(
                "asDouble",
                QinIrTypeRef.doubleType(),
                List.of(new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of())),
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
