package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.runtime.JavaEsmGlobal;

import java.util.List;
import java.util.Map;

/**
 * Proves a generated ESM export slot followed by a fixed object property lowers
 * through the static export facade instead of dynamic member lookup.
 */
public final class QinJvmStaticExportSlotMemberSmokeTestMain {
    private QinJvmStaticExportSlotMemberSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String slotName = "__qesm_m5_e_TokenKind";
        Object slot = JavaEsmGlobal.__qin_export_slot__();
        JavaEsmGlobal.__qin_export_init__(slot, Map.of("Var", "Var"));
        JavaEsmGlobal.__qin_bind_global__(slotName, slot);

        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "StaticExportSlotMemberService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(method(slotName)));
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
        Object result = instance.getClass().getDeclaredMethod("kind").invoke(instance);
        if (!"Var".equals(result)) {
            throw new IllegalStateException("Unexpected static export member result: " + result);
        }
        assertLoweredModuleAliasExportSlotMember();
        System.out.println("QinJvmStaticExportSlotMemberSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method(String slotName) {
        QinIrBuiltinCallExpression globalSlot = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_global__",
                List.of(new QinIrStringLiteral(slotName)));
        QinIrBuiltinCallExpression exportedTokenKind = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_export_get__",
                List.of(globalSlot));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrPropertyAccessExpression(
                exportedTokenKind,
                "Var")));
        return new QinIrMethodDeclaration(
                "kind",
                QinIrTypeRef.stringType(),
                List.of(),
                List.of(),
                null,
                body,
            List.of(),
            null,
            false);
    }

    private static void assertLoweredModuleAliasExportSlotMember() throws Exception {
        String slotName = "__qesm_m6_e_TokenKind";
        Object slot = JavaEsmGlobal.__qin_export_slot__();
        JavaEsmGlobal.__qin_export_init__(slot, Map.of("Var", "Var"));
        JavaEsmGlobal.__qin_bind_global__(slotName, slot);

        QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                const __qesm_m6_e_TokenKind = __qin_global__("__qesm_m6_e_TokenKind")
                const TokenKind = __qin_export_get__(__qesm_m6_e_TokenKind)

                class StaticExportModuleAliasService {
                  kind(): string {
                    return TokenKind.Var
                  }
                }
                """);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass("StaticExportModuleAliasService").getDeclaredConstructor().newInstance();
        Object result = instance.getClass().getDeclaredMethod("kind").invoke(instance);
        if (!"Var".equals(result)) {
            throw new IllegalStateException("Unexpected lowered module alias export member result: " + result);
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
