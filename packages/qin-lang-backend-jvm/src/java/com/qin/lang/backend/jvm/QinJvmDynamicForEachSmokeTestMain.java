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
 * Proves declaration for...of over a TypeScript/Qin dynamic value uses the
 * standard Qin runtime iterable boundary instead of requiring static Iterable
 * typing at compile time.
 */
public final class QinJvmDynamicForEachSmokeTestMain {
    private QinJvmDynamicForEachSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement("count", new QinIrNumberLiteral(0)),
                new QinIrForEachStatement(
                        "value",
                        new QinIrIdentifierReference("values"),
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
                "DynamicForEachService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "count",
                        QinIrTypeRef.doubleType(),
                        List.of(new QinIrParameter(
                                "values",
                                QinIrTypeRef.classType("java.lang.Object"),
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
        Object result = defined.getDeclaredMethod("count", Object.class)
                .invoke(instance, List.of("a", "b", "c", "d"));
        if (!Double.valueOf(4).equals(result)) {
            throw new IllegalStateException("Unexpected dynamic for...of count: " + result);
        }

        System.out.println("QinJvmDynamicForEachSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
