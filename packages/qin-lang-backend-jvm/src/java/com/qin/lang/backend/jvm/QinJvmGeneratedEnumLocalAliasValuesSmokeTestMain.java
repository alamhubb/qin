package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.runtime.JavaEsmGlobal;

import java.util.List;
import java.util.Map;

/**
 * Proves a generated-local enum keeps ownership when an external Java enum has
 * the same flattened alias key in the declaration index.
 */
public final class QinJvmGeneratedEnumLocalAliasValuesSmokeTestMain {
    private static final String LOCAL_KIND = "com_subhuti_parser_SubhutiStaticGrammarPlan$Kind";
    private static final String NATIVE_KIND = "com.subhuti.parser.SubhutiStaticGrammarPlan$Kind";

    private QinJvmGeneratedEnumLocalAliasValuesSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrTypeRef enumType = QinIrTypeRef.classType(LOCAL_KIND);
        QinIrClassDeclaration generatedEnum = new QinIrClassDeclaration(
                null,
                LOCAL_KIND,
                QinIrTypeRef.classType("java.lang.Enum"),
                List.of(),
                List.of(enumField("OR"), enumField("OPTION")),
                List.of());
        QinIrClassDeclaration probe = new QinIrClassDeclaration(
                null,
                "GeneratedEnumAliasProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "first",
                        enumType,
                        List.of(),
                        List.of(),
                        new QinIrElementAccessExpression(
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference(LOCAL_KIND),
                                        "values",
                                        List.of()),
                                new QinIrNumberLiteral(0.0d)))));
        QinIrClassDeclaration classLiteralProbe = new QinIrClassDeclaration(
                null,
                "GeneratedEnumClassLiteralAliasProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "first",
                        enumType,
                        List.of(),
                        List.of(),
                        new QinIrElementAccessExpression(
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrJavaClassLiteralExpression(
                                                "SubhutiStaticGrammarPlan$Kind",
                                                NATIVE_KIND),
                                        "values",
                                        List.of()),
                                new QinIrNumberLiteral(0.0d)))));
        QinIrClassDeclaration staticCallProbe = new QinIrClassDeclaration(
                null,
                "GeneratedEnumStaticAliasProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "first",
                        enumType,
                        List.of(),
                        List.of(),
                        new QinIrElementAccessExpression(
                                new QinIrStaticMethodCallExpression(
                                        "SubhutiStaticGrammarPlan$Kind",
                                        NATIVE_KIND,
                                        "values",
                                        List.of()),
                                new QinIrNumberLiteral(0.0d)))));
        QinIrClassDeclaration nativeExternal = new QinIrClassDeclaration(
                "com.subhuti.parser",
                "SubhutiStaticGrammarPlan$Kind",
                QinIrTypeRef.classType("java.lang.Enum"),
                List.of(),
                List.of(enumField("OR"), enumField("OPTION")),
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
                List.of(generatedEnum, probe, classLiteralProbe, staticCallProbe));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(
                program,
                Map.of(NATIVE_KIND, nativeExternal));
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> enumClass = loader.loadClass(LOCAL_KIND);
        Class<?> probeClass = loader.loadClass("GeneratedEnumAliasProbe");
        Class<?> classLiteralProbeClass = loader.loadClass("GeneratedEnumClassLiteralAliasProbe");
        Class<?> staticCallProbeClass = loader.loadClass("GeneratedEnumStaticAliasProbe");
        Object first = JavaEsmGlobal.__qin_init_enum_value(
                enumClass.getDeclaredConstructor().newInstance(),
                "OR",
                0.0d);
        Object second = JavaEsmGlobal.__qin_init_enum_value(
                enumClass.getDeclaredConstructor().newInstance(),
                "OPTION",
                1.0d);
        enumClass.getField("__qin_field_OR").set(null, first);
        enumClass.getField("__qin_field_OPTION").set(null, second);

        Object probeInstance = probeClass.getDeclaredConstructor().newInstance();
        Object result = probeClass.getDeclaredMethod("first").invoke(probeInstance);
        if (result != first) {
            throw new IllegalStateException(
                    "Generated enum values() returned wrong identity: " + result + " expected " + first);
        }
        Object classLiteralProbeInstance = classLiteralProbeClass.getDeclaredConstructor().newInstance();
        Object classLiteralResult = classLiteralProbeClass.getDeclaredMethod("first").invoke(classLiteralProbeInstance);
        if (classLiteralResult != first) {
            throw new IllegalStateException(
                    "Class-literal enum values() returned wrong identity: "
                            + classLiteralResult
                            + " expected "
                            + first);
        }
        Object staticCallProbeInstance = staticCallProbeClass.getDeclaredConstructor().newInstance();
        Object staticCallResult = staticCallProbeClass.getDeclaredMethod("first").invoke(staticCallProbeInstance);
        if (staticCallResult != first) {
            throw new IllegalStateException(
                    "Static-call enum values() returned wrong identity: "
                            + staticCallResult
                            + " expected "
                            + first);
        }
        if (!enumClass.isInstance(result)) {
            throw new IllegalStateException("Generated enum value is not local generated type: " + result.getClass());
        }
        if (!enumClass.isInstance(classLiteralResult)) {
            throw new IllegalStateException(
                    "Class-literal generated enum value is not local generated type: "
                            + classLiteralResult.getClass());
        }
        if (!enumClass.isInstance(staticCallResult)) {
            throw new IllegalStateException(
                    "Static-call generated enum value is not local generated type: "
                            + staticCallResult.getClass());
        }

        System.out.println("QinJvmGeneratedEnumLocalAliasValuesSmokeTestMain OK");
    }

    private static QinIrFieldDeclaration enumField(String name) {
        return new QinIrFieldDeclaration(
                "__qin_field_" + name,
                QinIrTypeRef.classType(LOCAL_KIND),
                List.of(),
                null,
                true);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
