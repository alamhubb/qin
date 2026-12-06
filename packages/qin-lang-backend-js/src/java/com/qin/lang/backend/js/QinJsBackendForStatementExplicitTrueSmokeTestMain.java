package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrForStatement;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrLocalVariableDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.ir.QinIrUpdateExpression;

import java.util.List;
import java.util.Set;

/**
 * Proves Java-style for(;; update) lowers to an explicit static boolean
 * condition in generated TypeScript instead of an empty parser edge.
 */
public final class QinJsBackendForStatementExplicitTrueSmokeTestMain {
    private QinJsBackendForStatementExplicitTrueSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrForStatement loop = new QinIrForStatement(
                List.of(new QinIrLocalVariableDeclaration(
                        "offset",
                        new QinIrNumberLiteral(1),
                        QinIrTypeRef.intType())),
                List.of(),
                null,
                List.of(new QinIrUpdateExpression(
                        new QinIrIdentifierReference("offset"),
                        "++",
                        false)),
                List.of(new QinIrReturnStatement(new QinIrNumberLiteral(1))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                "probe",
                "ForExplicitTrueProbe",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "run",
                        QinIrTypeRef.intType(),
                        List.of(),
                        List.of(),
                        null,
                        List.of(loop),
                        List.of(),
                        null,
                        false)));
        QinIrProgram program = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(declaration));
        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        if (!ts.contains("for (let offset: number = 1.0; true; offset++)")) {
            throw new IllegalStateException("Expected explicit true for missing for-condition, got:\n" + ts);
        }
        if (ts.contains("; ; offset++")) {
            throw new IllegalStateException("For statement must not emit an empty condition:\n" + ts);
        }

        System.out.println("QinJsBackendForStatementExplicitTrueSmokeTestMain OK");
    }
}
