package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves no-parameter expression-bodied declaration methods can record local
 * variable types without writing to the immutable empty parameter-type scope.
 */
public final class QinDeclarationIrNoParameterLocalConstReturnSmokeTestMain {
    private QinDeclarationIrNoParameterLocalConstReturnSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class NoParameterLocalProbe {
                  value() {
                    const answer: number = 42
                    return answer
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "NoParameterLocalProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing NoParameterLocalProbe declaration"));
        QinIrMethodDeclaration method = declaration.methods().stream()
                .filter(candidate -> "value".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing value method"));
        if (method.returnExpression() == null && method.bodyStatements().isEmpty()) {
            throw new IllegalStateException("Expected lowered method body");
        }

        System.out.println("QinDeclarationIrNoParameterLocalConstReturnSmokeTestMain passed.");
    }
}
