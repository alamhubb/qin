package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;

import java.util.Map;

/**
 * Proves a fully qualified generated declaration class name used directly in source
 * lowers to a static declaration constructor even when it is not imported locally.
 */
public final class QinDeclarationIrQualifiedExternalConstructorSmokeTestMain {
    private QinDeclarationIrQualifiedExternalConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class Holder {
                  static make(): com_subhuti_parser_SubhutiDecisionProgram$TokenClass {
                    return new com_subhuti_parser_SubhutiDecisionProgram$TokenClass("Identifier", null)
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(
                text,
                Map.of("__qesm_m78_e_TokenClass", "com_subhuti_parser_SubhutiDecisionProgram$TokenClass"));
        QinIrMethodDeclaration makeMethod = null;
        for (QinIrClassDeclaration classDeclaration : program.classDeclarations()) {
            if (!"Holder".equals(classDeclaration.simpleName())) {
                continue;
            }
            for (QinIrMethodDeclaration method : classDeclaration.methods()) {
                if ("make".equals(method.name())) {
                    makeMethod = method;
                    break;
                }
            }
            if (makeMethod != null) {
                break;
            }
        }
        if (makeMethod == null) {
            throw new IllegalStateException("Expected Holder.make to be lowered");
        }
        if (makeMethod.bodyStatements().size() != 1
                || !(makeMethod.bodyStatements().get(0) instanceof QinIrReturnStatement returnStatement)) {
            throw new IllegalStateException("Expected Holder.make to lower one return statement");
        }
        if (!(returnStatement.value() instanceof QinIrJavaNewExpression javaNewExpression)) {
            throw new IllegalStateException("Expected qualified external constructor to lower to Java new, got: "
                    + (returnStatement.value() == null
                            ? "<null>"
                            : returnStatement.value().getClass().getSimpleName()));
        }
        if (!"com_subhuti_parser_SubhutiDecisionProgram$TokenClass".equals(javaNewExpression.ownerBinaryName())) {
            throw new IllegalStateException("Unexpected constructor owner: " + javaNewExpression.ownerBinaryName());
        }

        System.out.println("QinDeclarationIrQualifiedExternalConstructorSmokeTestMain passed.");
    }
}
