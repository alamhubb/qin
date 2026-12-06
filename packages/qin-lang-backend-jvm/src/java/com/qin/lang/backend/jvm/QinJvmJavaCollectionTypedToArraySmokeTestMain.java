package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrArrayCreationExpression;
import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFunctionLiteral;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrTypeRef;

import java.lang.reflect.Array;
import java.util.List;
import java.util.Map;

/**
 * Proves List.toArray(new T[0]) stays on the Java array overload instead of
 * selecting the Java 11 IntFunction overload.
 */
public final class QinJvmJavaCollectionTypedToArraySmokeTestMain {
    private QinJvmJavaCollectionTypedToArraySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "JavaCollectionTypedToArrayProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "values",
                                QinIrTypeRef.classType("java.lang.String[]"),
                                List.of(),
                                List.of(),
                                null,
                                body(BodyMode.JAVA_ARRAY_CREATION),
                                List.of(),
                                null,
                                false),
                        new QinIrMethodDeclaration(
                                "valuesFromGeneratedTsShape",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                List.of(),
                                null,
                                body(BodyMode.ARRAY_FROM_NULLS),
                                List.of(),
                                null,
                                false),
                        new QinIrMethodDeclaration(
                                "valuesFromGeneratedTsAliasArrayLiteral",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                List.of(),
                                null,
                                body(BodyMode.ALIAS_ARRAY_LITERAL),
                                List.of(),
                                null,
                                false)));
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
                List.of(declaration));
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object service = loader.loadClass(declaration.binaryName()).getDeclaredConstructor().newInstance();
        Object result = service.getClass().getDeclaredMethod("values").invoke(service);
        if (result == null || !result.getClass().isArray() || result.getClass().getComponentType() != String.class) {
            throw new IllegalStateException("Expected String[] result, got: "
                    + (result == null ? "null" : result.getClass().getName()));
        }
        if (Array.getLength(result) != 2 || !"a".equals(Array.get(result, 0)) || !"b".equals(Array.get(result, 1))) {
            throw new IllegalStateException("Unexpected typed toArray contents");
        }
        Object generatedTsResult = service.getClass().getDeclaredMethod("valuesFromGeneratedTsShape").invoke(service);
        if (generatedTsResult == null
                || !generatedTsResult.getClass().isArray()
                || generatedTsResult.getClass().getComponentType() != Object.class
                || Array.getLength(generatedTsResult) != 2
                || !"a".equals(Array.get(generatedTsResult, 0))
                || !"b".equals(Array.get(generatedTsResult, 1))) {
            throw new IllegalStateException("Unexpected generated TS typed toArray contents");
        }
        Object aliasArrayLiteralResult = service.getClass()
                .getDeclaredMethod("valuesFromGeneratedTsAliasArrayLiteral")
                .invoke(service);
        if (aliasArrayLiteralResult == null
                || !aliasArrayLiteralResult.getClass().isArray()
                || aliasArrayLiteralResult.getClass().getComponentType() != Object.class
                || Array.getLength(aliasArrayLiteralResult) != 2
                || !"a".equals(Array.get(aliasArrayLiteralResult, 0))
                || !"b".equals(Array.get(aliasArrayLiteralResult, 1))) {
            throw new IllegalStateException("Unexpected generated TS alias array-literal toArray contents");
        }
        System.out.println("QinJvmJavaCollectionTypedToArraySmokeTestMain passed.");
    }

    private static List<QinIrStatement> body(BodyMode mode) {
        boolean generatedTsAliasArrayLiteral = mode == BodyMode.ALIAS_ARRAY_LITERAL;
        return List.of(
                new QinIrLocalDeclarationStatement(
                        "items",
                        new QinIrJavaNewExpression(
                                generatedTsAliasArrayLiteral ? "__QinJavaUtilArrayList" : "java.util.ArrayList",
                                generatedTsAliasArrayLiteral ? "__QinJavaUtilArrayList" : "java.util.ArrayList",
                                List.of()),
                        generatedTsAliasArrayLiteral
                                ? QinIrTypeRef.classType("java.lang.Object")
                                : QinIrTypeRef.classType("java.util.ArrayList")),
                new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("items"),
                        "add",
                        List.of(new QinIrStringLiteral("a")))),
                new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("items"),
                        "add",
                        List.of(new QinIrStringLiteral("b")))),
                new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("items"),
                        "toArray",
                        List.of(mode == BodyMode.ARRAY_FROM_NULLS
                                ? generatedTsArrayFromNulls(0)
                                : mode == BodyMode.ALIAS_ARRAY_LITERAL
                                ? new QinIrArrayLiteral(List.of())
                                : new QinIrArrayCreationExpression(
                                        QinIrTypeRef.stringType(),
                                        List.of(new QinIrNumberLiteral(0)),
                                        0)))));
    }

    private static QinIrInstanceMethodCallExpression generatedTsArrayFromNulls(int length) {
        return new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("Array"),
                "from",
                List.of(
                        new QinIrObjectLiteral(List.of(new QinIrObjectProperty(
                                "length",
                                new QinIrNumberLiteral(length)))),
                        new QinIrFunctionLiteral(new QinIrNullLiteral())));
    }

    private enum BodyMode {
        JAVA_ARRAY_CREATION,
        ARRAY_FROM_NULLS,
        ALIAS_ARRAY_LITERAL
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
