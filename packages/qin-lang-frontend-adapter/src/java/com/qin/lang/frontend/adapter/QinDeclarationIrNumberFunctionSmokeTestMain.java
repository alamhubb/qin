package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves generated SDK-style declaration classes retain methods that use the
 * standard JavaScript Number(value) conversion in a local declaration.
 */
public final class QinDeclarationIrNumberFunctionSmokeTestMain {
    private QinDeclarationIrNumberFunctionSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class Input {
                  readBytes(length: any): any {
                    const count = Number(length);
                    return count;
                  }
                }

                class User {
                  use(input: Input): any {
                    return input.readBytes(1);
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration input = program.classDeclarations().stream()
                .filter(candidate -> "Input".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Input declaration class was not retained"));
        require(hasMethod(input, "readBytes", 1), "Input.readBytes retained");
        require(program.classDeclarations().stream()
                        .anyMatch(candidate -> "User".equals(candidate.binaryName())),
                "User declaration class retained");
        System.out.println("QinDeclarationIrNumberFunctionSmokeTestMain passed.");
    }

    private static boolean hasMethod(QinIrClassDeclaration declaration, String name, int parameterCount) {
        for (QinIrMethodDeclaration method : declaration.methods()) {
            if (name.equals(method.name()) && method.parameters().size() == parameterCount) {
                return true;
            }
        }
        return false;
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
