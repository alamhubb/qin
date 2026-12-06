package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStatementExpression;

/**
 * Proves generated TypeScript receiver ascriptions carry Java owner facts into
 * declaration IR for inherited generic-field method calls.
 */
public final class QinDeclarationIrAscribedReceiverOwnerSmokeTestMain {
    private QinDeclarationIrAscribedReceiverOwnerSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class com_slime_parser_consumer_SlimeTokenConsumer {
                  Dot() {
                    return null;
                  }
                }

                class AscribedReceiverProbe {
                  run() {
                    const receiver: com_slime_parser_consumer_SlimeTokenConsumer = this.__qin_field_tokenConsumer;
                    receiver.Dot();
                    return null;
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "AscribedReceiverProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing AscribedReceiverProbe declaration"));
        QinIrMethodDeclaration method = declaration.methods().stream()
                .filter(candidate -> "run".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing run method"));
        if (method.bodyStatements().size() != 3
                || !(method.bodyStatements().get(1) instanceof QinIrStatementExpression statementExpression)
                || !(statementExpression.expression() instanceof QinIrInstanceMethodCallExpression call)
                || !"com_slime_parser_consumer_SlimeTokenConsumer".equals(call.ownerBinaryName())) {
            throw new IllegalStateException("Expected ascribed receiver owner, got " + method.bodyStatements());
        }

        System.out.println("QinDeclarationIrAscribedReceiverOwnerSmokeTestMain passed.");
    }
}
