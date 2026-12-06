package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIfStatement;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;

/** Proves Java instanceof pattern variables keep their owner type in branch bodies. */
public final class QinJavaAstIrLowererPatternVariableOwnerSmokeTestMain {
    private QinJavaAstIrLowererPatternVariableOwnerSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource("""
                class PatternVariableOwnerProbe {
                    double value(Object variantKey) {
                        if (variantKey instanceof Number number) {
                            return number.doubleValue();
                        }
                        return -1;
                    }
                }
                """);
        QinIrClassDeclaration declaration = program.classDeclarations().get(0);
        QinIrMethodDeclaration method = declaration.methods().stream()
                .filter(candidate -> "value".equals(candidate.name()))
                .findFirst()
                .orElseThrow();
        QinIrIfStatement ifStatement = method.bodyStatements().stream()
                .filter(QinIrIfStatement.class::isInstance)
                .map(QinIrIfStatement.class::cast)
                .findFirst()
                .orElseThrow();
        QinIrStatement firstConsequent = ifStatement.consequent().get(0);
        if (!(firstConsequent instanceof QinIrReturnStatement returnStatement)
                || !(returnStatement.value() instanceof QinIrInstanceMethodCallExpression call)
                || !"java.lang.Number".equals(call.ownerBinaryName())
                || !"doubleValue".equals(call.methodName())) {
            throw new IllegalStateException("Expected number.doubleValue() to keep java.lang.Number owner, got: "
                    + firstConsequent);
        }
        System.out.println("QinJavaAstIrLowererPatternVariableOwnerSmokeTestMain OK");
    }
}
