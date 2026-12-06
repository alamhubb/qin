package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.lang.reflect.Array;
import java.util.List;
import java.util.Map;

/**
 * Proves the Qin Java SDK Arrays.sort(array, from, to) facade mutates the
 * standard dynamic Object[] path emitted for generated TypeScript.
 */
public final class QinJvmArraysSortRangeDynamicArraySmokeTestMain {
    private QinJvmArraysSortRangeDynamicArraySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ArraysSortRangeDynamicArrayService",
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
        Object[] values = new Object[] {3, 1, 2, 0};
        Object result = instance.getClass().getDeclaredMethod("sortFirst", Object.class, Object.class)
                .invoke(instance, values, 3);
        if (!Integer.valueOf(1).equals(result)
                || !Integer.valueOf(1).equals(Array.get(values, 0))
                || !Integer.valueOf(2).equals(Array.get(values, 1))
                || !Integer.valueOf(3).equals(Array.get(values, 2))
                || !Integer.valueOf(0).equals(Array.get(values, 3))) {
            throw new IllegalStateException("Unexpected Arrays.sort range result: " + List.of(values));
        }
        System.out.println("QinJvmArraysSortRangeDynamicArraySmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(
                new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                        new QinIrJavaClassLiteralExpression("__QinJavaUtilArrays", "java.util.Arrays"),
                        "sort",
                        List.of(
                                new QinIrIdentifierReference("items"),
                                new QinIrNumberLiteral(0),
                                new QinIrIdentifierReference("count")))),
                new QinIrReturnStatement(new QinIrElementAccessExpression(
                        new QinIrIdentifierReference("items"),
                        new QinIrNumberLiteral(0))));
        return new QinIrMethodDeclaration(
                "sortFirst",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(
                        new QinIrParameter("items", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                        new QinIrParameter("count", QinIrTypeRef.classType("java.lang.Object"), List.of())),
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
