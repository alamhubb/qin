package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrAssignmentExpression;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrForEachStatement;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves generated-style Object[] values can be consumed by declaration
 * for...of bytecode without requiring java.lang.Iterable.
 */
public final class QinJvmObjectArrayForEachSmokeTestMain {
    private QinJvmObjectArrayForEachSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement("count", new QinIrNumberLiteral(0)),
                new QinIrForEachStatement(
                        "item",
                        new QinIrIdentifierReference("items"),
                        List.of(new QinIrStatementExpression(new QinIrAssignmentExpression(
                                new QinIrIdentifierReference("count"),
                                "=",
                                new QinIrBuiltinCallExpression(
                                        "Global",
                                        "__qin_binary__",
                                        List.of(
                                                new QinIrStringLiteral("+"),
                                                new QinIrIdentifierReference("count"),
                                                new QinIrNumberLiteral(1))))))),
                new QinIrReturnStatement(new QinIrIdentifierReference("count")));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ObjectArrayForEachService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "count",
                        QinIrTypeRef.doubleType(),
                        List.of(new QinIrParameter(
                                "items",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of())),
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

        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, declaration.binaryName());
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("count", Object[].class)
                .invoke(instance, (Object) new Object[]{"a", "b", "c"});
        if (!Double.valueOf(3).equals(result)) {
            throw new IllegalStateException("Unexpected Object[] for...of count: " + result);
        }

        System.out.println("QinJvmObjectArrayForEachSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
