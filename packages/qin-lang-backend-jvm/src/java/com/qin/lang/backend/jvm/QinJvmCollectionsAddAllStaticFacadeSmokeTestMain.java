package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated static facade calls to Collections.addAll(Collection, T...)
 * preserve Java varargs-array semantics on the JVM declaration backend.
 */
public final class QinJvmCollectionsAddAllStaticFacadeSmokeTestMain {
    private QinJvmCollectionsAddAllStaticFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "CollectionsAddAllStaticFacadeService",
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
                .invoke(instance, new Object[] {new Object[] {"left", "right"}});
        if (!(result instanceof Number number) || number.intValue() != 2) {
            throw new IllegalStateException("Expected Collections.addAll to add two values, got: " + result);
        }
        System.out.println("QinJvmCollectionsAddAllStaticFacadeSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrStaticMethodCallExpression addAll = new QinIrStaticMethodCallExpression(
                "__QinJavaUtilCollections",
                "java.util.Collections",
                "addAll",
                List.of(new QinIrIdentifierReference("target"), new QinIrIdentifierReference("items")));
        QinIrInstanceMethodCallExpression size = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("target"),
                "java.util.ArrayList",
                "size",
                List.of());
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "target",
                        new QinIrJavaNewExpression("__QinJavaUtilArrayList", "java.util.ArrayList", List.of()),
                        QinIrTypeRef.classType("java.util.ArrayList")),
                new QinIrStatementExpression(addAll),
                new QinIrReturnStatement(size));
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
