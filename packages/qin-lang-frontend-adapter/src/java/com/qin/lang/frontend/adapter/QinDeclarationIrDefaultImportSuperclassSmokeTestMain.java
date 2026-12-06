package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a default-imported parser class remains a resolvable superclass name
 * after frontend lowering.
 */
public final class QinDeclarationIrDefaultImportSuperclassSmokeTestMain {
    private QinDeclarationIrDefaultImportSuperclassSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                const QinParser = __qin_export_get__(__qesm_m169_e_com_qin_parser_QinParser)

                class CssTsParser extends QinParser {
                  label(): string {
                    return "default-import-superclass"
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(
                text,
                Map.of("__qesm_m169_e_com_qin_parser_QinParser", "com_qin_parser_QinParser"));
        if (program.classDeclarations().size() != 1) {
            throw new IllegalStateException("Expected one class declaration, got "
                    + program.classDeclarations().size());
        }
        QinIrClassDeclaration declaration = program.classDeclarations().get(0);
        if (!"com_qin_parser_QinParser".equals(declaration.superType().binaryName())) {
            throw new IllegalStateException("Unexpected IR superclass: " + declaration.superType());
        }

        System.out.println("QinDeclarationIrDefaultImportSuperclassSmokeTestMain passed.");
    }
}
