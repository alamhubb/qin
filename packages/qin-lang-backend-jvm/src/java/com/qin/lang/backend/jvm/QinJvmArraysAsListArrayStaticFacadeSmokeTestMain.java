package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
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
 * Proves generated __QinJavaUtilArrays.asListArray(array) lowers to a fixed
 * JVM helper instead of an unknown dynamic/static JavaScript method shape.
 */
public final class QinJvmArraysAsListArrayStaticFacadeSmokeTestMain {
    private QinJvmArraysAsListArrayStaticFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ArraysAsListArrayStaticFacadeService",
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
        Object result = instance.getClass().getDeclaredMethod("copyCount", Object.class)
                .invoke(instance, new Object[] {new Object[] {"left", "right", "tail"}});
        if (!(result instanceof Number number) || number.intValue() != 3) {
            throw new IllegalStateException("Expected Arrays.asListArray to expose three values, got: " + result);
        }
        System.out.println("QinJvmArraysAsListArrayStaticFacadeSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrStaticMethodCallExpression asList = new QinIrStaticMethodCallExpression(
                "__QinJavaUtilArrays",
                "java.util.Arrays",
                "asListArray",
                List.of(new QinIrIdentifierReference("items")));
        QinIrInstanceMethodCallExpression size = new QinIrInstanceMethodCallExpression(
                asList,
                "java.util.ArrayList",
                "size",
                List.of());
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(size));
        return new QinIrMethodDeclaration(
                "copyCount",
                QinIrTypeRef.intType(),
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
