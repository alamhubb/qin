package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves reference fields can use the standard declaration expression emitter
 * for non-literal initializer expressions.
 */
public final class QinJvmBuiltinFieldInitializerSmokeTestMain {
    private QinJvmBuiltinFieldInitializerSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrFieldDeclaration field = new QinIrFieldDeclaration(
                "cssStyles",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                new QinIrBuiltinCallExpression(
                        "Global",
                        "__qin_conditional__",
                        List.of(
                                new QinIrBooleanLiteral(true),
                                new QinIrStringLiteral("ok"),
                                new QinIrStringLiteral("bad"))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "BuiltinFieldInitializerService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(field),
                List.of());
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
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object value = defined.getDeclaredMethod("getCssStyles").invoke(instance);
        if (!"ok".equals(value)) {
            throw new IllegalStateException("Unexpected builtin field initializer value: " + value);
        }
        System.out.println("QinJvmBuiltinFieldInitializerSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
