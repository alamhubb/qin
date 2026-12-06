package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves StringBuilder.length() compiles as a fixed JVM instance method.
 */
public final class QinJvmStringBuilderLengthStaticSmokeTestMain {
    private QinJvmStringBuilderLengthStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "StringBuilderLengthStaticProbe",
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
                List.of(declaration));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> defined = loader.loadClass(declaration.binaryName());
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("length").invoke(instance);
        if (!(result instanceof Number number) || number.intValue() != 3) {
            throw new IllegalStateException("Unexpected StringBuilder.length result: " + result);
        }
        System.out.println("QinJvmStringBuilderLengthStaticSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrInstanceMethodCallExpression length = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("builder"),
                "java.lang.StringBuilder",
                "length",
                List.of());
        QinIrInstanceMethodCallExpression setLength = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("builder"),
                "java.lang.StringBuilder",
                "setLength",
                List.of(new com.qin.lang.ir.QinIrNumberLiteral(3.0d)));
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "builder",
                        new QinIrJavaNewExpression(
                                "__QinJavaLangStringBuilder",
                                "java.lang.StringBuilder",
                                List.of(new QinIrStringLiteral("abcdef"))),
                        QinIrTypeRef.classType("java.lang.StringBuilder")),
                new QinIrStatementExpression(setLength),
                new QinIrReturnStatement(length));
        return new QinIrMethodDeclaration(
                "length",
                QinIrTypeRef.intType(),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
