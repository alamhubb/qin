package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves generated ESM classes keep their statically lowerable declaration
 * surface even when a later runtime helper method uses unsupported dynamic
 * JavaScript constructs. Unsupported methods must still fail if called; they
 * must not erase earlier ordinary methods such as getName().
 */
public final class QinDeclarationIrPartialClassSmokeTestMain {
    private QinDeclarationIrPartialClassSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class GeneratedCst {
                  __qin_field_name: string | null = null as any;
                  __qin_field_children: any = null as any;

                  getName(): any {
                    return this.__qin_field_name;
                  }

                  getChildren(name: string): any {
                    return this.__qin_field_children.stream().filter(__qin_java_functional((c) => {
                      return c.getName();
                    }));
                  }
                }

                class UsesGeneratedCst {
                  read(node: GeneratedCst): any {
                    return node.getName();
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration generatedCst = program.classDeclarations().stream()
                .filter(candidate -> "GeneratedCst".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("GeneratedCst declaration class was not retained"));
        require(hasMethod(generatedCst, "getName", 0), "GeneratedCst.getName retained");
        require(!hasMethod(generatedCst, "getChildren", 1), "unsupported GeneratedCst.getChildren omitted");
        require(program.classDeclarations().stream()
                        .anyMatch(candidate -> "UsesGeneratedCst".equals(candidate.binaryName())),
                "UsesGeneratedCst declaration class retained");

        System.out.println("QinDeclarationIrPartialClassSmokeTestMain passed.");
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
