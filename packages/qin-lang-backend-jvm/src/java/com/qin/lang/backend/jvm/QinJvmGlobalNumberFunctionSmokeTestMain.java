package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves declaration JVM classes can emit the standard JavaScript Number(value)
 * global call used by generated SDK facade methods.
 */
public final class QinJvmGlobalNumberFunctionSmokeTestMain {
    private QinJvmGlobalNumberFunctionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "UsesNumberFunction",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "toNumber",
                        QinIrTypeRef.doubleType(),
                        List.of(new QinIrParameter(
                                "value",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of())),
                        List.of(),
                        new QinIrBuiltinCallExpression(
                                "Global",
                                "__qin_number__",
                                List.of(new QinIrIdentifierReference("value"))))));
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
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("toNumber", Object.class).invoke(instance, "42");
        if (!(result instanceof Double number) || Double.compare(number, 42.0d) != 0) {
            throw new IllegalStateException("Unexpected Number(value) result: " + result);
        }
        System.out.println("QinJvmGlobalNumberFunctionSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
