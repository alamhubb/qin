package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrProgram;

/**
 * Smoke test for callable fields lowered through __qin_call__ instead of instance-method dispatch.
 */
public final class QinDeclarationIrCallableFieldSmokeTestMain {
    private QinDeclarationIrCallableFieldSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class CacheProbe {
                  __removalListener: any = null

                  fire(key: any, value: any, cause: any) {
                    return this.__removalListener(key, value, cause)
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing class declaration"));
        QinIrMethodDeclaration fire = declaration.methods().stream()
                .filter(candidate -> "fire".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing fire method"));
        if (!(fire.returnExpression() instanceof QinIrBuiltinCallExpression builtin)
                || !"__qin_call__".equals(builtin.methodName())) {
            throw new IllegalStateException("Expected callable field to lower to __qin_call__, got "
                    + fire.returnExpression());
        }
        if (!(builtin.arguments().get(0) instanceof QinIrPropertyAccessExpression propertyAccess)
                || !(propertyAccess.receiver() instanceof QinIrThisExpression)
                || !"__removalListener".equals(propertyAccess.propertyName())) {
            throw new IllegalStateException("Expected first callable argument to be this.__removalListener, got "
                    + builtin.arguments().get(0));
        }

        System.out.println("QinDeclarationIrCallableFieldSmokeTestMain passed.");
    }
}
