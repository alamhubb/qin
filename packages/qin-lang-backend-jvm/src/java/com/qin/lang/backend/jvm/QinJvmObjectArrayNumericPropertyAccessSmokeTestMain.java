package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves generated declaration code that represents {@code args[1]} as a
 * numeric property over an {@code Object[]} lowers to an array load.
 */
public final class QinJvmObjectArrayNumericPropertyAccessSmokeTestMain {
    private QinJvmObjectArrayNumericPropertyAccessSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ObjectArrayNumericPropertyAccessService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "second",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "values",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of())),
                        List.of(),
                        new QinIrPropertyAccessExpression(
                                new QinIrIdentifierReference("values"),
                                "1.0"))));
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
        Object result = defined.getDeclaredMethod("second", Object[].class)
                .invoke(instance, (Object) new Object[] { "a", "b", "c" });
        if (!"b".equals(result)) {
            throw new IllegalStateException("Unexpected numeric array property access result: " + result);
        }

        System.out.println("QinJvmObjectArrayNumericPropertyAccessSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
