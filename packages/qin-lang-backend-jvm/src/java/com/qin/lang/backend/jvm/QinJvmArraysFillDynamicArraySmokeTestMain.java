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
 * Proves the Qin Java SDK Arrays.fill(array, value) facade mutates dynamic
 * arrays on the JVM .class path.
 */
public final class QinJvmArraysFillDynamicArraySmokeTestMain {
    private QinJvmArraysFillDynamicArraySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ArraysFillDynamicArrayService",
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
        Object[] objectValues = new Object[] {3, 1, 2};
        Object objectResult = instance.getClass().getDeclaredMethod("fillFirst", Object.class)
                .invoke(instance, (Object) objectValues);
        if (!Double.valueOf(-1.0d).equals(objectResult)
                || !Double.valueOf(-1.0d).equals(Array.get(objectValues, 2))) {
            throw new IllegalStateException("Unexpected Object[] Arrays.fill result: " + List.of(objectValues));
        }

        int[] intValues = new int[] {3, 1, 2};
        Object intResult = instance.getClass().getDeclaredMethod("fillFirst", Object.class)
                .invoke(instance, (Object) intValues);
        if (!Integer.valueOf(-1).equals(intResult) || Array.getInt(intValues, 2) != -1) {
            throw new IllegalStateException("Unexpected int[] Arrays.fill result: " + intResult);
        }
        System.out.println("QinJvmArraysFillDynamicArraySmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(
                new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                        new QinIrJavaClassLiteralExpression("__QinJavaUtilArrays", "java.util.Arrays"),
                        "fill",
                        List.of(
                                new QinIrIdentifierReference("items"),
                                new QinIrNumberLiteral(-1)))),
                new QinIrReturnStatement(new QinIrElementAccessExpression(
                        new QinIrIdentifierReference("items"),
                        new QinIrNumberLiteral(0))));
        return new QinIrMethodDeclaration(
                "fillFirst",
                QinIrTypeRef.classType("java.lang.Object"),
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
