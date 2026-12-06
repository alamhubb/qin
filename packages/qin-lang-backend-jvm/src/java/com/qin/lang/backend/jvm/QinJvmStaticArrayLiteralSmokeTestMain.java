package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves array literals emit a static java.util.List, not the dynamic JS array wrapper.
 */
public final class QinJvmStaticArrayLiteralSmokeTestMain {
    private QinJvmStaticArrayLiteralSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrMethodDeclaration items = new QinIrMethodDeclaration(
                "items",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                new QinIrPropertyAccessExpression(new QinIrThisExpression(), "items"));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "StaticArrayLiteralProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "items",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        new QinIrArrayLiteral(List.of(
                                new QinIrStringLiteral("alpha"),
                                new QinIrNumberLiteral(2.0d))))),
                List.of(items));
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
        Object result = defined.getDeclaredMethod("items").invoke(defined.getDeclaredConstructor().newInstance());
        if (!(result instanceof List<?> values) || values.size() != 2 || !"alpha".equals(values.get(0))) {
            throw new IllegalStateException("Unexpected static array literal result: " + result);
        }
        System.out.println("QinJvmStaticArrayLiteralSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
