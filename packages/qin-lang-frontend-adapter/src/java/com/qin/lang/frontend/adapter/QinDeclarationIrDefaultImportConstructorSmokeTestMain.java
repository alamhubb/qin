package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a default-imported parser class remains a resolvable constructor owner
 * after frontend lowering.
 */
public final class QinDeclarationIrDefaultImportConstructorSmokeTestMain {
    private QinDeclarationIrDefaultImportConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                const CssTsParser = __qin_export_get__(__qesm_m169_e_com_qin_parser_QinParser)

                const parser = new CssTsParser("default-import-constructor")
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(
                text,
                Map.of("__qesm_m169_e_com_qin_parser_QinParser", "com_qin_parser_QinParser"));
        QinIrConstDeclaration parserDeclaration = null;
        for (QinIrConstDeclaration declaration : program.declarations()) {
            if ("parser".equals(declaration.name())) {
                parserDeclaration = declaration;
                break;
            }
        }
        if (parserDeclaration == null) {
            throw new IllegalStateException("Expected parser declaration to be lowered");
        }
        if (!(parserDeclaration.initializer() instanceof QinIrJavaNewExpression javaNewExpression)) {
            throw new IllegalStateException("Expected parser initializer to lower to Java new, got: "
                    + parserDeclaration.initializer().getClass().getSimpleName());
        }
        if (!"com_qin_parser_QinParser".equals(javaNewExpression.ownerBinaryName())) {
            throw new IllegalStateException("Unexpected constructor owner: " + javaNewExpression.ownerBinaryName());
        }

        System.out.println("QinDeclarationIrDefaultImportConstructorSmokeTestMain passed.");
    }
}
