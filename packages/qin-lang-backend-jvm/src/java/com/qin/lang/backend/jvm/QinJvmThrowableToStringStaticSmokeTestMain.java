package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrShortCircuitExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves Throwable.toString string checks and concatenation stay static.
 */
public final class QinJvmThrowableToStringStaticSmokeTestMain {
    private QinJvmThrowableToStringStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrPropertyAccessExpression message = new QinIrPropertyAccessExpression(new QinIrThisExpression(), "message");
        QinIrPropertyAccessExpression name = new QinIrPropertyAccessExpression(new QinIrThisExpression(), "name");
        QinIrBuiltinCallExpression messageNull = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_binary__",
                List.of(new QinIrStringLiteral("=="), message, new QinIrNullLiteral()));
        QinIrBuiltinCallExpression messageEmpty = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_binary__",
                List.of(new QinIrStringLiteral("==="), message, new QinIrStringLiteral("")));
        QinIrBuiltinCallExpression nameColon = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_binary__",
                List.of(new QinIrStringLiteral("+"), name, new QinIrStringLiteral(": ")));
        QinIrBuiltinCallExpression fullText = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_binary__",
                List.of(new QinIrStringLiteral("+"), nameColon, message));
        QinIrMethodDeclaration toString = new QinIrMethodDeclaration(
                "toString",
                QinIrTypeRef.stringType(),
                List.of(),
                List.of(),
                new QinIrBuiltinCallExpression(
                        "Global",
                        "__qin_conditional__",
                        List.of(new QinIrShortCircuitExpression(messageNull, "||", messageEmpty), name, fullText)));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "__QinJavaLangThrowable",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(
                        new QinIrFieldDeclaration(
                                "name",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                new QinIrStringLiteral("Error")),
                        new QinIrFieldDeclaration(
                                "message",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                new QinIrStringLiteral("boom"))),
                List.of(toString));
        byte[] classBytes = new QinJvmDeclarationClassEmitter().compileSingleClass(
                new QinIrProgram(
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(declaration)),
                declaration.binaryName());
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), classBytes);
        Object result = defined.getDeclaredMethod("toString").invoke(defined.getDeclaredConstructor().newInstance());
        if (!"Error: boom".equals(result)) {
            throw new IllegalStateException("Unexpected Throwable.toString result: " + result);
        }
        System.out.println("QinJvmThrowableToStringStaticSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
