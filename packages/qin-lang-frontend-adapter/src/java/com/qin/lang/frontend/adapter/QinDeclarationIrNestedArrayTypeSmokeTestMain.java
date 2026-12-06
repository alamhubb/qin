package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeKind;
import com.qin.lang.ir.QinIrTypeRef;

/** Proves TypeScript number[][] annotations preserve nested static array element types. */
public final class QinDeclarationIrNestedArrayTypeSmokeTestMain {
    private QinDeclarationIrNestedArrayTypeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class MatrixProbe {
                  read(matrix: number[][], variantId: number, occurrenceId: number): number {
                    const row: number[] = matrix[variantId]
                    const value: number = row[occurrenceId]
                    return value
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "MatrixProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing MatrixProbe declaration"));
        QinIrMethodDeclaration read = declaration.methods().stream()
                .filter(candidate -> "read".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing read method"));

        QinIrParameter matrix = read.parameters().get(0);
        requireArrayOfArrayOfNumber(matrix.type(), "matrix parameter");
        QinIrLocalDeclarationStatement row = local(read, "row");
        requireArrayOfNumber(row.declaredType(), "row local");

        System.out.println("QinDeclarationIrNestedArrayTypeSmokeTestMain OK");
    }

    private static QinIrLocalDeclarationStatement local(QinIrMethodDeclaration method, String name) {
        for (QinIrStatement statement : method.bodyStatements()) {
            if (statement instanceof QinIrLocalDeclarationStatement local
                    && name.equals(local.name())) {
                return local;
            }
        }
        throw new IllegalStateException("Missing local declaration: " + name);
    }

    private static void requireArrayOfArrayOfNumber(QinIrTypeRef type, String label) {
        requireArray(type, label);
        if (type.typeArguments().isEmpty()) {
            throw new IllegalStateException(label + " missing outer element type: " + type);
        }
        requireArrayOfNumber(type.typeArguments().get(0), label + " element");
    }

    private static void requireArrayOfNumber(QinIrTypeRef type, String label) {
        requireArray(type, label);
        if (type.typeArguments().isEmpty()
                || type.typeArguments().get(0).kind() != QinIrTypeKind.DOUBLE) {
            throw new IllegalStateException(label + " should be number[], got " + type);
        }
    }

    private static void requireArray(QinIrTypeRef type, String label) {
        if (type == null
                || type.kind() != QinIrTypeKind.CLASS
                || !"java.lang.Object[]".equals(type.binaryName())) {
            throw new IllegalStateException(label + " should be Object[] carrier, got " + type);
        }
    }
}
