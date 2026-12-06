package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves Java static fields that are boxed constants keep their boxed owner
 * type when a generated property access is immediately followed by an instance
 * call. This is the generated shape of Boolean.TRUE.equals(booleanField).
 */
public final class QinJvmJavaBooleanStaticFieldEqualsSmokeTestMain {
    private QinJvmJavaBooleanStaticFieldEqualsSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "JavaBooleanStaticFieldEqualsService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "__qin_field_hasLineBreakBefore",
                        QinIrTypeRef.booleanType(),
                        List.of(),
                        new QinIrBooleanLiteral(true),
                        false)),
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
        Object result = instance.getClass().getDeclaredMethod("hasLineBreakBefore").invoke(instance);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected Boolean.TRUE.equals result: " + result);
        }
        System.out.println("QinJvmJavaBooleanStaticFieldEqualsSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                new QinIrPropertyAccessExpression(
                        new QinIrJavaClassLiteralExpression("__QinJavaLangBoolean", "java.lang.Boolean"),
                        "TRUE"),
                "equals",
                List.of(new QinIrPropertyAccessExpression(
                        new QinIrThisExpression(),
                        "__qin_field_hasLineBreakBefore")))));
        return new QinIrMethodDeclaration(
                "hasLineBreakBefore",
                QinIrTypeRef.booleanType(),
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
