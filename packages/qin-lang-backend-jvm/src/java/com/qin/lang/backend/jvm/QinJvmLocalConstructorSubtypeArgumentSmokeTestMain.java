package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

public final class QinJvmLocalConstructorSubtypeArgumentSmokeTestMain {
    private QinJvmLocalConstructorSubtypeArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration base = new QinIrClassDeclaration(
                null,
                "LocalCtorAssignableBase",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of());
        QinIrClassDeclaration derived = new QinIrClassDeclaration(
                null,
                "LocalCtorAssignableDerived",
                QinIrTypeRef.classType("LocalCtorAssignableBase"),
                List.of(),
                List.of(),
                List.of());
        QinIrClassDeclaration options = new QinIrClassDeclaration(
                null,
                "LocalCtorAssignableOptions",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(
                                new QinIrParameter(
                                        "consumer",
                                        QinIrTypeRef.classType("LocalCtorAssignableBase"),
                                        List.of()),
                                new QinIrParameter(
                                        "payload",
                                        QinIrTypeRef.classType("java.lang.Object"),
                                        List.of())),
                        List.of(),
                        null)));
        QinIrClassDeclaration use = new QinIrClassDeclaration(
                null,
                "LocalCtorAssignableUse",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "build",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        new QinIrJavaNewExpression(
                                "LocalCtorAssignableOptions",
                                "LocalCtorAssignableOptions",
                                List.of(
                                        new QinIrJavaNewExpression(
                                                "LocalCtorAssignableDerived",
                                                "LocalCtorAssignableDerived",
                                                List.of()),
                                        new QinIrStringLiteral("payload"))))));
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
                List.of(base, derived, options, use));
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("LocalCtorAssignableBase", compiled.get("LocalCtorAssignableBase"));
        loader.define("LocalCtorAssignableDerived", compiled.get("LocalCtorAssignableDerived"));
        loader.define("LocalCtorAssignableOptions", compiled.get("LocalCtorAssignableOptions"));
        Class<?> useClass = loader.define("LocalCtorAssignableUse", compiled.get("LocalCtorAssignableUse"));

        Object value = useClass.getMethod("build").invoke(useClass.getDeclaredConstructor().newInstance());
        if (value == null || !"LocalCtorAssignableOptions".equals(value.getClass().getName())) {
            throw new IllegalStateException("Expected local constructor subclass argument to resolve, value=" + value);
        }
        System.out.println("QinJvmLocalConstructorSubtypeArgumentSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
