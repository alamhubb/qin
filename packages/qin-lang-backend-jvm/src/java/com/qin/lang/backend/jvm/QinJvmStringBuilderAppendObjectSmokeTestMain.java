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
 * Proves Object-typed arguments resolve StringBuilder.append(Object), not an
 * arbitrary reference overload.
 */
public final class QinJvmStringBuilderAppendObjectSmokeTestMain {
    private QinJvmStringBuilderAppendObjectSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "sb",
                        new QinIrJavaNewExpression(
                                "StringBuilder",
                                "java.lang.StringBuilder",
                                List.of())),
                new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("sb"),
                        "append",
                        List.of(new QinIrStringLiteral("Token(")))),
                new QinIrLocalDeclarationStatement(
                        "token",
                        new QinIrJavaNewExpression(
                                "Object",
                                "java.lang.Object",
                                List.of())),
                new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("sb"),
                        "append",
                        List.of(new QinIrIdentifierReference("token")))),
                new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("sb"),
                        "toString",
                        List.of())));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "StringBuilderAppendObjectService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "render",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        null,
                        body,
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
        Class<?> defined = new ByteArrayClassLoader().define(
                declaration.binaryName(),
                compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("render").invoke(instance);
        if (result == null || !result.toString().startsWith("Token(java.lang.Object@")) {
            throw new IllegalStateException("Unexpected StringBuilder.append(Object) result: " + result);
        }
        System.out.println("QinJvmStringBuilderAppendObjectSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
