package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves export default class lowers through the same static declaration path as class.
 */
public final class QinDeclarationIrExportDefaultClassSmokeTestMain {
    private QinDeclarationIrExportDefaultClassSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                export default class ExportedDefaultProbe {
                  static build(): ExportedDefaultProbe {
                    return new ExportedDefaultProbe()
                  }
                  value(): number {
                    return 1
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        if (program.classDeclarations().size() != 1) {
            throw new IllegalStateException("Expected one class declaration, got "
                    + program.classDeclarations().size());
        }
        QinIrClassDeclaration declaration = program.classDeclarations().get(0);
        if (!"ExportedDefaultProbe".equals(declaration.simpleName())) {
            throw new IllegalStateException("Unexpected class declaration: " + declaration.simpleName());
        }
        if (declaration.methods().stream().noneMatch(method -> "build".equals(method.name()) && method.staticMethod())) {
            throw new IllegalStateException("Missing static build method on exported default class declaration");
        }
        QinIrConstDeclaration valueDeclaration = program.declarations().stream()
                .filter(candidate -> "ExportedDefaultProbe".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing exported default class value declaration"));
        if (valueDeclaration.initializer() == null) {
            throw new IllegalStateException("Expected exported default class value initializer");
        }

        System.out.println("QinDeclarationIrExportDefaultClassSmokeTestMain passed.");
    }
}
