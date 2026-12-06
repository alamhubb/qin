package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated class receivers may use the standard dynamic method bridge
 * when the static type is a generated base class and the runtime value is a
 * generated subtype that owns the method.
 */
public final class QinJvmGeneratedSubtypeDynamicMethodSmokeTestMain {
    private QinJvmGeneratedSubtypeDynamicMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration base = new QinIrClassDeclaration(
                null,
                "com_slime_ast_Expression",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of());
        QinIrClassDeclaration child = new QinIrClassDeclaration(
                null,
                "com_slime_ast_SpreadElement",
                QinIrTypeRef.classType("com_slime_ast_Expression"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "argument",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.of(),
                        new QinIrStringLiteral("spread-ok"))));
        QinIrClassDeclaration probe = new QinIrClassDeclaration(
                null,
                "GeneratedSubtypeDynamicMethodProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "read",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "value",
                                QinIrTypeRef.classType("com_slime_ast_Expression"),
                                List.of())),
                        List.of(),
                        new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("value"),
                                "argument",
                                List.of()))));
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
                List.of(base, child, probe));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> baseClass = loader.define("com_slime_ast_Expression", compiled.get("com_slime_ast_Expression"));
        Class<?> childClass = loader.define("com_slime_ast_SpreadElement", compiled.get("com_slime_ast_SpreadElement"));
        Class<?> probeClass = loader.define("GeneratedSubtypeDynamicMethodProbe", compiled.get("GeneratedSubtypeDynamicMethodProbe"));
        Object childInstance = childClass.getDeclaredConstructor().newInstance();
        Object probeInstance = probeClass.getDeclaredConstructor().newInstance();
        Object result = probeClass.getDeclaredMethod("read", baseClass).invoke(probeInstance, childInstance);
        if (!"spread-ok".equals(result)) {
            throw new IllegalStateException("Unexpected generated subtype dynamic method result: " + result);
        }

        System.out.println("QinJvmGeneratedSubtypeDynamicMethodSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
