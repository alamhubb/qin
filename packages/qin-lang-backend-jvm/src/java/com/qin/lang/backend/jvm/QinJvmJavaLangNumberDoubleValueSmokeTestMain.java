package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/** Proves __QinJavaLangNumber.doubleValue(value) compiles on the JVM path. */
public final class QinJvmJavaLangNumberDoubleValueSmokeTestMain {
    private QinJvmJavaLangNumberDoubleValueSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "JavaLangNumberDoubleValueService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(method(), numericReceiverMethod(), shortCircuitNumericReceiverMethod()));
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
        Object result = instance.getClass().getDeclaredMethod("coerce", Object.class).invoke(instance, 7);
        if (!(result instanceof Double value) || value != 7.0d) {
            throw new IllegalStateException("Unexpected Number.doubleValue result: " + result);
        }
        Object intResult = instance.getClass().getDeclaredMethod("asInt", double.class).invoke(instance, 7.9d);
        if (!(intResult instanceof Integer intValue) || intValue != 7) {
            throw new IllegalStateException("Unexpected numeric receiver intValue result: " + intResult);
        }
        Object shortCircuitResult = instance.getClass().getDeclaredMethod("sameWhenPresent", double.class, double.class)
                .invoke(instance, 3.0d, 3.0d);
        if (!Boolean.TRUE.equals(shortCircuitResult)) {
            throw new IllegalStateException("Unexpected short-circuit intValue result: " + shortCircuitResult);
        }
        System.out.println("QinJvmJavaLangNumberDoubleValueSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                new QinIrJavaClassLiteralExpression("__QinJavaLangNumber", "java.lang.Number"),
                "doubleValue",
                List.of(new QinIrIdentifierReference("value")))));
        return new QinIrMethodDeclaration(
                "coerce",
                QinIrTypeRef.doubleType(),
                List.of(new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration numericReceiverMethod() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("value"),
                null,
                "intValue",
                List.of())));
        return new QinIrMethodDeclaration(
                "asInt",
                QinIrTypeRef.intType(),
                List.of(new QinIrParameter("value", QinIrTypeRef.doubleType(), List.of())),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration shortCircuitNumericReceiverMethod() {
        QinIrInstanceMethodCallExpression left = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("left"),
                null,
                "intValue",
                List.of());
        QinIrInstanceMethodCallExpression right = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("right"),
                null,
                "intValue",
                List.of());
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrBuiltinCallExpression(
                "Global",
                "__qin_binary__",
                List.of(new QinIrStringLiteral("=="), left, right))));
        return new QinIrMethodDeclaration(
                "sameWhenPresent",
                QinIrTypeRef.booleanType(),
                List.of(
                        new QinIrParameter("left", QinIrTypeRef.doubleType(), List.of()),
                        new QinIrParameter("right", QinIrTypeRef.doubleType(), List.of())),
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
