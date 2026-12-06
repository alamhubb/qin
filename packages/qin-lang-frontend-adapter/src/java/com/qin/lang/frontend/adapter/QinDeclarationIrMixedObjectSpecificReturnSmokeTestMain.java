package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Smoke test for methods whose generated-TS bodies mix a specific constructor
 * return with an any/Object return path.
 */
public final class QinDeclarationIrMixedObjectSpecificReturnSmokeTestMain {
    private QinDeclarationIrMixedObjectSpecificReturnSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class Super {}

                class Owner {
                  createBaseExpression(flag: boolean, fallback: any): any {
                    if (flag) {
                      return new Super()
                    }
                    return fallback
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        QinIrClassDeclaration owner = program.classDeclarations().stream()
                .filter(candidate -> "Owner".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing Owner declaration"));
        QinIrMethodDeclaration method = owner.methods().stream()
                .filter(candidate -> "createBaseExpression".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing createBaseExpression method"));
        String binaryName = method.returnType().binaryName();
        if (!"java.lang.Object".equals(binaryName)) {
            throw new IllegalStateException("Expected Object return type, got " + method.returnType());
        }

        System.out.println("QinDeclarationIrMixedObjectSpecificReturnSmokeTestMain passed.");
    }
}
