package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves Java numeric facade parse helpers lower bare parseInt calls statically.
 */
public final class QinJvmJavaLangParseFacadeStaticSmokeTestMain {
    private QinJvmJavaLangParseFacadeStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration integerRuntime = parseRuntimeDeclaration(
                "__QinJavaLangIntegerRuntime",
                "parseInt",
                List.of(
                        new QinIrIdentifierReference("parseInt"),
                        new QinIrIdentifierReference("value"),
                        defaultRadixExpression()));
        QinIrClassDeclaration longRuntime = longRuntimeDeclaration();
        QinIrClassDeclaration doubleRuntime = parseRuntimeDeclaration(
                "__QinJavaLangDoubleRuntime",
                "parseDouble",
                List.of(
                        new QinIrIdentifierReference("parseFloat"),
                        new QinIrStringLiteral("3.5")));
        QinJvmDeclarationClassEmitter emitter = new QinJvmDeclarationClassEmitter();

        Class<?> integerClass = new ByteArrayClassLoader().define(
                integerRuntime.binaryName(),
                emitter.compileSingleClass(singleClassProgram(integerRuntime), integerRuntime.binaryName()));
        Object integerInstance = integerClass.getDeclaredConstructor().newInstance();
        Object integerResult = integerClass.getDeclaredMethod("parseInt", Object.class, Object.class)
                .invoke(integerInstance, "ff", 16.0d);
        if (!(integerResult instanceof Double value) || Double.compare(value, 255.0d) != 0) {
            throw new IllegalStateException("Unexpected Integer.parseInt facade result: " + integerResult);
        }

        Class<?> longClass = new ByteArrayClassLoader().define(
                longRuntime.binaryName(),
                emitter.compileSingleClass(singleClassProgram(longRuntime), longRuntime.binaryName()));
        Object longInstance = longClass.getDeclaredConstructor().newInstance();
        Object longResult = longClass.getDeclaredMethod("parseLong", Object.class, Object.class)
                .invoke(longInstance, "ignored", new Object());
        if (!(longResult instanceof Double longValue) || Double.compare(longValue, 42.0d) != 0) {
            throw new IllegalStateException("Unexpected Long.parseLong facade result: " + longResult);
        }
        Object longText = longClass.getDeclaredMethod("toString", Object.class, Object.class)
                .invoke(longInstance, 255.0d, 16.0d);
        if (!"ff".equals(longText)) {
            throw new IllegalStateException("Unexpected Long.toString facade result: " + longText);
        }

        Class<?> doubleClass = new ByteArrayClassLoader().define(
                doubleRuntime.binaryName(),
                emitter.compileSingleClass(singleClassProgram(doubleRuntime), doubleRuntime.binaryName()));
        Object doubleInstance = doubleClass.getDeclaredConstructor().newInstance();
        Object doubleResult = doubleClass.getDeclaredMethod("parseDouble", Object.class, Object.class)
                .invoke(doubleInstance, "ignored", new Object());
        if (!(doubleResult instanceof Double doubleValue) || Double.compare(doubleValue, 3.5d) != 0) {
            throw new IllegalStateException("Unexpected Double.parseDouble facade result: " + doubleResult);
        }
        System.out.println("QinJvmJavaLangParseFacadeStaticSmokeTestMain passed.");
    }

    private static QinIrClassDeclaration parseRuntimeDeclaration(
            String binaryName,
            String methodName,
            List<com.qin.lang.ir.QinIrExpression> callArguments) {
        QinIrMethodDeclaration method = new QinIrMethodDeclaration(
                methodName,
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(
                        new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                        new QinIrParameter("radix", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                new QinIrBuiltinCallExpression("Global", "__qin_call__", callArguments));
        return new QinIrClassDeclaration(
                null,
                binaryName,
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(method));
    }

    private static QinIrClassDeclaration longRuntimeDeclaration() {
        QinIrMethodDeclaration parseLong = new QinIrMethodDeclaration(
                "parseLong",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(
                        new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                        new QinIrParameter("radix", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                new QinIrBuiltinCallExpression(
                        "Global",
                        "__qin_call__",
                        List.of(
                                new QinIrIdentifierReference("parseInt"),
                                new QinIrStringLiteral("42"))));
        QinIrMethodDeclaration toString = new QinIrMethodDeclaration(
                "toString",
                QinIrTypeRef.stringType(),
                List.of(
                        new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                        new QinIrParameter("radix", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                new com.qin.lang.ir.QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("value"),
                        "toString",
                        List.of(defaultRadixExpression())));
        return new QinIrClassDeclaration(
                null,
                "__QinJavaLangLongRuntime",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(parseLong, toString));
    }

    private static QinIrBuiltinCallExpression defaultRadixExpression() {
        return new QinIrBuiltinCallExpression(
                "Global",
                "__qin_conditional__",
                List.of(
                        new QinIrBuiltinCallExpression(
                                "Global",
                                "__qin_binary__",
                                List.of(
                                        new QinIrStringLiteral("==="),
                                        new QinIrIdentifierReference("radix"),
                                        new QinIrIdentifierReference("undefined"))),
                        new QinIrNumberLiteral(10.0d),
                        new QinIrIdentifierReference("radix")));
    }

    private static QinIrProgram singleClassProgram(QinIrClassDeclaration declaration) {
        return new QinIrProgram(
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
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
