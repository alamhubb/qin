package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.runtime.JavaEsmGlobal;

import java.util.List;
import java.util.Map;

/**
 * Proves generated enum-like classes can use Java-style valueOf(String) even
 * when valueOf is not a declared static method on the generated class.
 */
public final class QinJvmGeneratedEnumValueOfSmokeTestMain {
    private QinJvmGeneratedEnumValueOfSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrTypeRef enumType = QinIrTypeRef.classType("GeneratedReason");
        QinIrClassDeclaration generatedEnum = new QinIrClassDeclaration(
                null,
                "GeneratedReason",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(
                        enumField("FIRST", 0),
                        enumField("SECOND", 1)),
                List.of());
        QinIrClassDeclaration probe = new QinIrClassDeclaration(
                null,
                "GeneratedEnumValueOfProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "lookup",
                                enumType,
                                List.of(),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("GeneratedReason"),
                                        "valueOf",
                                        List.of(new QinIrStringLiteral("SECOND")))),
                        new QinIrMethodDeclaration(
                                "values",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("GeneratedReason"),
                                        "values",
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
                List.of(generatedEnum, probe));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> enumClass = loader.define("GeneratedReason", compiled.get("GeneratedReason"));
        Class<?> probeClass = loader.define("GeneratedEnumValueOfProbe", compiled.get("GeneratedEnumValueOfProbe"));
        Object first = JavaEsmGlobal.__qin_init_enum_value(
                enumClass.getDeclaredConstructor().newInstance(),
                "FIRST",
                0.0d);
        Object second = JavaEsmGlobal.__qin_init_enum_value(
                enumClass.getDeclaredConstructor().newInstance(),
                "SECOND",
                1.0d);
        enumClass.getField("__qin_field_FIRST").set(null, first);
        enumClass.getField("__qin_field_SECOND").set(null, second);
        Object instance = probeClass.getDeclaredConstructor().newInstance();
        Object result = probeClass.getDeclaredMethod("lookup").invoke(instance);
        Object expected = enumClass.getField("__qin_field_SECOND").get(null);
        if (result != expected) {
            throw new IllegalStateException("Unexpected generated enum valueOf result: " + result);
        }
        Object[] values = (Object[]) probeClass.getDeclaredMethod("values").invoke(instance);
        if (values.length != 2 || values[0] != first || values[1] != second) {
            throw new IllegalStateException("Unexpected generated enum values result: " + List.of(values));
        }

        System.out.println("QinJvmGeneratedEnumValueOfSmokeTestMain passed.");
    }

    private static QinIrFieldDeclaration enumField(String name, int ordinal) {
        return new QinIrFieldDeclaration(
                "__qin_field_" + name,
                QinIrTypeRef.classType("GeneratedReason"),
                List.of(),
                null,
                true);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
