package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Smoke test for forward same-class method resolution before the callee appears in source order.
 */
public final class QinDeclarationIrForwardMethodCallSmokeTestMain {
    private QinDeclarationIrForwardMethodCallSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class ForwardProbe {
                  first(value: any) {
                    return this.second(value)
                  }

                  second(value: any) {
                    return value
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing class declaration"));
        QinIrMethodDeclaration first = declaration.methods().stream()
                .filter(candidate -> "first".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing first method"));
        if (!(first.returnExpression() instanceof QinIrInstanceMethodCallExpression call)
                || !"second".equals(call.methodName())) {
            throw new IllegalStateException("Expected forward call to resolve to same-class instance method, got "
                    + first.returnExpression());
        }

        System.out.println("QinDeclarationIrForwardMethodCallSmokeTestMain passed.");
    }
}
