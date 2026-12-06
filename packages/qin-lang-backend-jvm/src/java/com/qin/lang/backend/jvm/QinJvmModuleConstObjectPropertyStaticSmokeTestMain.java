package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;

import java.util.Map;

/**
 * Proves exported const object properties keep fixed static IR values in
 * declaration classes instead of lowering through module-ref dynamic lookup.
 */
public final class QinJvmModuleConstObjectPropertyStaticSmokeTestMain {
    private QinJvmModuleConstObjectPropertyStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                    export const CssTsContextualKeywordTypes = {
                      Css: "css",
                    } as const

                    export default class CssTsTokenConsumerProbe {
                      Css(): string {
                        return CssTsContextualKeywordTypes.Css
                      }
                    }
                    """);
            requireStaticStringReturn(program);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader();
            for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
                loader.define(entry.getKey(), entry.getValue());
            }
            Object instance = loader.loadClass("CssTsTokenConsumerProbe").getDeclaredConstructor().newInstance();
            Object result = instance.getClass().getDeclaredMethod("Css").invoke(instance);
            if (!"css".equals(result)) {
                throw new IllegalStateException("Unexpected module const object property result: " + result);
            }
            System.out.println("QinJvmModuleConstObjectPropertyStaticSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static void requireStaticStringReturn(QinIrProgram program) {
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "CssTsTokenConsumerProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing lowered probe class"));
        QinIrMethodDeclaration method = declaration.methods().stream()
                .filter(candidate -> "Css".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing lowered Css method"));
        QinIrExpression returned = returnedExpression(method);
        if (!(returned instanceof QinIrStringLiteral literal) || !"css".equals(literal.value())) {
            throw new IllegalStateException("Expected static string-literal property return, got: " + returned);
        }
    }

    private static QinIrExpression returnedExpression(QinIrMethodDeclaration method) {
        if (method.returnExpression() != null) {
            return method.returnExpression();
        }
        for (QinIrStatement statement : method.bodyStatements()) {
            if (statement instanceof QinIrReturnStatement returnStatement) {
                return returnStatement.value();
            }
        }
        throw new IllegalStateException("Expected returned expression in lowered method: " + method);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
