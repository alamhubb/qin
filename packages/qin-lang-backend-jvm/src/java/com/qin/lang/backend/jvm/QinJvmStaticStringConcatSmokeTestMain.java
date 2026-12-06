package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves statically typed string '+' does not fall through to JavaEsmGlobal.__qin_binary__.
 */
public final class QinJvmStaticStringConcatSmokeTestMain {
    private QinJvmStaticStringConcatSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrMethodDeclaration concat = new QinIrMethodDeclaration(
                "concat",
                QinIrTypeRef.stringType(),
                List.of(new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                new QinIrBuiltinCallExpression(
                        "Global",
                        "__qin_binary__",
                        List.of(
                                new QinIrStringLiteral("+"),
                                new QinIrPropertyAccessExpression(new QinIrThisExpression(), "__text"),
                                new QinIrBuiltinCallExpression(
                                        "Global",
                                        "__qin_string__",
                                        List.of(new QinIrIdentifierReference("value"))))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "StaticStringConcatProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "__text",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        new QinIrStringLiteral("seed: "))),
                List.of(concat));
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
        Object result = defined.getDeclaredMethod("concat", Object.class).invoke(instance, 12.0d);
        if (!"seed: 12".equals(result)) {
            throw new IllegalStateException("Unexpected string concat result: " + result);
        }
        System.out.println("QinJvmStaticStringConcatSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
