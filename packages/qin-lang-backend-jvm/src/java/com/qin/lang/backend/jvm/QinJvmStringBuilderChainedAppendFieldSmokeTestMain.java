package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMemberAccessExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves chained StringBuilder.append can resolve a generated field access
 * argument such as key.append(":").append(item.__qin_field_tokenIndex).
 */
public final class QinJvmStringBuilderChainedAppendFieldSmokeTestMain {
    private QinJvmStringBuilderChainedAppendFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration item = new QinIrClassDeclaration(
                null,
                "StringBuilderAppendFieldItem",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "__qin_field_tokenIndex",
                        QinIrTypeRef.doubleType(),
                        List.of(),
                        new QinIrNumberLiteral(7.0),
                        false)),
                List.of());
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "StringBuilderAppendFieldService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(renderMethod(item.binaryName())));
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
                List.of(item, service));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass(service.binaryName()).getDeclaredConstructor().newInstance();
        Object result = instance.getClass().getDeclaredMethod("render").invoke(instance);
        if (result == null || !":7.0".equals(result.toString())) {
            throw new IllegalStateException("Unexpected chained append field result: " + result);
        }
        System.out.println("QinJvmStringBuilderChainedAppendFieldSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration renderMethod(String itemBinaryName) {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "key",
                        new QinIrJavaNewExpression(
                                "StringBuilder",
                                "java.lang.StringBuilder",
                                List.of())),
                new QinIrLocalDeclarationStatement(
                        "item",
                        new QinIrJavaNewExpression(
                                "Item",
                                itemBinaryName,
                                List.of())),
                new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                        new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("key"),
                                "append",
                                List.of(new QinIrStringLiteral(":"))),
                        "append",
                        List.of(new QinIrMemberAccessExpression("item", "__qin_field_tokenIndex")))));
        return new QinIrMethodDeclaration(
                "render",
                QinIrTypeRef.classType("java.lang.StringBuilder"),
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
