package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves Java SDK facade exports that arrive through the generated module
 * global slot can still be recognized as Java class owners for static fields.
 * This is the generated shape of __QinJavaLangInteger.MAX_VALUE when used as
 * OptionalInt.orElse(...).
 */
public final class QinJvmExportedJavaFacadeStaticFieldArgumentSmokeTestMain {
    private QinJvmExportedJavaFacadeStaticFieldArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ExportedJavaFacadeStaticFieldArgumentService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(method()));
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
                List.of(service));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass(service.binaryName()).getDeclaredConstructor().newInstance();
        Object result = instance.getClass().getDeclaredMethod("fallback").invoke(instance);
        if (!(result instanceof Integer value) || value != Integer.MAX_VALUE) {
            throw new IllegalStateException("Unexpected exported Integer.MAX_VALUE result: " + result);
        }
        assertLoweredExportedLongFacadeStaticFields();
        System.out.println("QinJvmExportedJavaFacadeStaticFieldArgumentSmokeTestMain OK");
    }

    private static void assertLoweredExportedLongFacadeStaticFields() throws Exception {
        QinIrProgram program = new com.qin.lang.frontend.adapter.QinFrontendLowerer().lowerSource("""
                const __qesm_m3_e___QinJavaLangLong = __qin_global__("__qesm_m3_e___QinJavaLangLong")
                const __QinJavaLangLong = __qin_export_get__(__qesm_m3_e___QinJavaLangLong)

                class ExportedLongFacadeStaticFieldService {
                  min(): any {
                    return __QinJavaLangLong.MIN_VALUE
                  }

                  max(): any {
                    return __QinJavaLangLong.MAX_VALUE
                  }
                }
                """);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass("ExportedLongFacadeStaticFieldService")
                .getDeclaredConstructor()
                .newInstance();
        assertLong("min", Long.MIN_VALUE, instance.getClass().getDeclaredMethod("min").invoke(instance));
        assertLong("max", Long.MAX_VALUE, instance.getClass().getDeclaredMethod("max").invoke(instance));
    }

    private static void assertLong(String methodName, long expected, Object result) {
        if (!(result instanceof Long value) || value.longValue() != expected) {
            throw new IllegalStateException(
                    "Unexpected exported Long." + methodName + " result: " + result + ", expected " + expected);
        }
    }

    private static QinIrMethodDeclaration method() {
        QinIrBuiltinCallExpression globalSlot = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_global__",
                List.of(new QinIrStringLiteral("__qesm_m3_e___QinJavaLangInteger")));
        QinIrBuiltinCallExpression exportedIntegerFacade = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_export_get__",
                List.of(globalSlot));
        QinIrPropertyAccessExpression maxValue = new QinIrPropertyAccessExpression(
                exportedIntegerFacade,
                "MAX_VALUE");
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                new QinIrInstanceMethodCallExpression(
                        new QinIrJavaClassLiteralExpression("OptionalInt", "java.util.OptionalInt"),
                        "empty",
                        List.of()),
                "orElse",
                List.of(maxValue))));
        return new QinIrMethodDeclaration(
                "fallback",
                QinIrTypeRef.intType(),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
