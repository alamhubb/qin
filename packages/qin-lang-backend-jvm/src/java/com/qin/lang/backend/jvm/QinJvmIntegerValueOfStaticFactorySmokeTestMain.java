package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Smoke test for boxed static factory resolution when generated TS passes any/Object values
 * through java.lang.Integer.valueOf(...).
 */
public final class QinJvmIntegerValueOfStaticFactorySmokeTestMain {
    private QinJvmIntegerValueOfStaticFactorySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "IntegerValueOfStaticFactoryService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "box",
                        QinIrTypeRef.classType("java.lang.Integer"),
                        List.of(new com.qin.lang.ir.QinIrParameter(
                                "value",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of())),
                        List.of(),
                        null,
                        List.of(new QinIrReturnStatement(new QinIrStaticMethodCallExpression(
                                "__QinJavaLangInteger",
                                "java.lang.Integer",
                                "valueOf",
                                List.of(new QinIrIdentifierReference("value"))))),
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
        Object result = defined.getDeclaredMethod("box", Object.class).invoke(instance, Double.valueOf(7.0d));
        if (!(result instanceof Integer value) || value.intValue() != 7) {
            throw new IllegalStateException("Expected Integer(7), got: " + result);
        }
        System.out.println("QinJvmIntegerValueOfStaticFactorySmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
