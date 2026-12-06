package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrIfStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves generated Global.__qin_binary__/__qin_unary__/__qin_logical__
 * condition trees can be emitted as JVM boolean if tests without falling
 * through to dynamic JS operator helpers.
 */
public final class QinJvmLogicalUnaryBooleanSmokeTestMain {
    private QinJvmLogicalUnaryBooleanSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrBuiltinCallExpression valuePresent = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_binary__",
                List.of(
                        new QinIrStringLiteral("!="),
                        new QinIrIdentifierReference("value"),
                        new QinIrNullLiteral()));
        QinIrBuiltinCallExpression notExists = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_unary__",
                List.of(
                        new QinIrStringLiteral("!"),
                        new QinIrIdentifierReference("exists")));
        QinIrBuiltinCallExpression test = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_logical__",
                List.of(new QinIrStringLiteral("&&"), valuePresent, notExists));
        QinIrMethodDeclaration accepts = new QinIrMethodDeclaration(
                "accepts",
                QinIrTypeRef.booleanType(),
                List.of(
                        new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                        new QinIrParameter("exists", QinIrTypeRef.booleanType(), List.of())),
                List.of(),
                null,
                List.of(new QinIrIfStatement(
                                test,
                                List.of(new QinIrReturnStatement(new QinIrBuiltinCallExpression(
                                        "Global",
                                        "__qin_binary__",
                                        List.of(
                                                new QinIrStringLiteral("==="),
                                                new QinIrStringLiteral("ok"),
                                                new QinIrStringLiteral("ok"))))),
                                List.of()),
                        new QinIrReturnStatement(new QinIrBuiltinCallExpression(
                                "Global",
                                "__qin_binary__",
                                List.of(
                                        new QinIrStringLiteral("!=="),
                                        new QinIrStringLiteral("ok"),
                                        new QinIrStringLiteral("ok"))))),
                List.of(),
                null,
                false);
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "LogicalUnaryBooleanService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(accepts));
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
        Object trueResult = defined.getDeclaredMethod("accepts", Object.class, boolean.class)
                .invoke(instance, "parent", false);
        Object falseResult = defined.getDeclaredMethod("accepts", Object.class, boolean.class)
                .invoke(instance, "parent", true);
        Object nullResult = defined.getDeclaredMethod("accepts", Object.class, boolean.class)
                .invoke(instance, null, false);
        if (!Boolean.TRUE.equals(trueResult)
                || !Boolean.FALSE.equals(falseResult)
                || !Boolean.FALSE.equals(nullResult)) {
            throw new IllegalStateException(
                    "Unexpected logical unary results: " + trueResult + ", " + falseResult + ", " + nullResult);
        }

        System.out.println("QinJvmLogicalUnaryBooleanSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
