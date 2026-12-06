package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves Java List receivers can use supported Qin/JavaScript array methods
 * such as slice through the standard array runtime helper.
 */
public final class QinJvmArrayListSliceDynamicMethodSmokeTestMain {
    private QinJvmArrayListSliceDynamicMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "items",
                        new QinIrJavaNewExpression(
                                "ArrayList",
                                "java.util.ArrayList",
                                List.of())),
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
                        "slice",
                        List.of(new QinIrNumberLiteral(1)))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ArrayListSliceDynamicMethodService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "tail",
                        QinIrTypeRef.classType("java.lang.Object"),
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
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> defined = loader.define(declaration.binaryName(), compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("tail").invoke(instance);
        if (!(result instanceof List<?> list) || list.size() != 1 || !"b".equals(list.get(0))) {
            throw new IllegalStateException("Unexpected ArrayList.slice result: " + result);
        }
        System.out.println("QinJvmArrayListSliceDynamicMethodSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
