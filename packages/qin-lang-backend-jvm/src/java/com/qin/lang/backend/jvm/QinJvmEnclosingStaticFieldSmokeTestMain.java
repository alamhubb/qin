package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a generated nested class can resolve an unqualified Java-style outer
 * static constant such as NO_MATCH to the generated outer __qin_field_* field.
 */
public final class QinJvmEnclosingStaticFieldSmokeTestMain {
    private QinJvmEnclosingStaticFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration outer = new QinIrClassDeclaration(
                null,
                "LookaheadLike",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "__qin_field_NO_MATCH",
                        QinIrTypeRef.intType(),
                        List.of(),
                        null,
                        true)),
                List.of());
        QinIrClassDeclaration inner = new QinIrClassDeclaration(
                null,
                "LookaheadLike$Ll1",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "select",
                        QinIrTypeRef.booleanType(),
                        List.of(),
                        List.of(),
                        new QinIrBuiltinCallExpression(
                                "Global",
                                "__qin_binary__",
                                List.of(
                                        new QinIrStringLiteral("=="),
                                        new QinIrIdentifierReference("NO_MATCH"),
                                        new QinIrNumberLiteral(-2))))));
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
                List.of(outer, inner));

        Map<String, byte[]> classBytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> outerClass = loader.define(outer.binaryName(), classBytes.get(outer.binaryName()));
        Class<?> innerClass = loader.define(inner.binaryName(), classBytes.get(inner.binaryName()));
        outerClass.getField("__qin_field_NO_MATCH").setInt(null, -2);
        Object instance = innerClass.getDeclaredConstructor().newInstance();
        Object result = innerClass.getDeclaredMethod("select").invoke(instance);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected enclosing static field result: " + result);
        }

        System.out.println("QinJvmEnclosingStaticFieldSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
