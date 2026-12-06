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
 * Proves a generated `any` collection argument can select a unique reflected
 * static reference method. This is the generated shape of List.copyOf(tokens).
 */
public final class QinJvmListCopyOfDynamicCollectionSmokeTestMain {
    private QinJvmListCopyOfDynamicCollectionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ListCopyOfDynamicCollectionService",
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
        Object result = instance.getClass().getDeclaredMethod("copySize", Object.class)
                .invoke(instance, List.of("a", "b", "c"));
        if (!(result instanceof Integer value) || value != 3) {
            throw new IllegalStateException("Unexpected List.copyOf size result: " + result);
        }
        System.out.println("QinJvmListCopyOfDynamicCollectionSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrInstanceMethodCallExpression copy = new QinIrInstanceMethodCallExpression(
                new QinIrJavaClassLiteralExpression("__QinJavaUtilList", "java.util.List"),
                "copyOf",
                List.of(new QinIrIdentifierReference("items")));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                copy,
                "size",
                List.of())));
        return new QinIrMethodDeclaration(
                "copySize",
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
