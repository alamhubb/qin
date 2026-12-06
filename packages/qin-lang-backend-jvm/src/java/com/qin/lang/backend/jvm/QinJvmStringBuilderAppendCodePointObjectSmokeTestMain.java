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
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a generated `any` numeric value can select a unique reflected Java
 * instance method with a primitive parameter and then unbox at the call site.
 * This is the generated shape of StringBuilder.appendCodePoint(codePoint).
 */
public final class QinJvmStringBuilderAppendCodePointObjectSmokeTestMain {
    private QinJvmStringBuilderAppendCodePointObjectSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "StringBuilderAppendCodePointObjectService",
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
        Object result = instance.getClass().getDeclaredMethod("append", Object.class).invoke(instance, Integer.valueOf(65));
        if (result == null || !"A".equals(result.toString())) {
            throw new IllegalStateException("Unexpected appendCodePoint result: " + result);
        }
        System.out.println("QinJvmStringBuilderAppendCodePointObjectSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "result",
                        new QinIrJavaNewExpression(
                                "StringBuilder",
                                "java.lang.StringBuilder",
                                List.of())),
                new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("result"),
                        "appendCodePoint",
                        List.of(new QinIrIdentifierReference("codePoint")))));
        return new QinIrMethodDeclaration(
                "append",
                QinIrTypeRef.classType("java.lang.StringBuilder"),
                List.of(new QinIrParameter(
                        "codePoint",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of())),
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
