package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrProgram;

/** Focused smoke for generated-package style {@code export const x = { ...y }} lowering. */
public final class QinExportConstObjectSpreadSmokeTestMain {
    private QinExportConstObjectSpreadSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                export const cssTsTokenName = {
                  ...SlimeTokenType,
                };
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        if (program.declarations().size() != 1) {
            throw new IllegalStateException("Expected one declaration, got " + program.declarations().size());
        }
        QinIrConstDeclaration declaration = program.declarations().get(0);
        if (!"cssTsTokenName".equals(declaration.name())) {
            throw new IllegalStateException("Unexpected declaration name: " + declaration.name());
        }
        if (!(declaration.initializer() instanceof QinIrBuiltinCallExpression objectAssign)) {
            throw new IllegalStateException(
                    "Expected object spread to lower to Object.assign, got "
                            + declaration.initializer().getClass().getSimpleName()
                            + ": "
                            + declaration.initializer());
        }
        if (!"Object".equals(objectAssign.receiverName()) || !"assign".equals(objectAssign.methodName())) {
            throw new IllegalStateException("Expected Object.assign, got " + objectAssign);
        }
        if (objectAssign.arguments().size() != 2
                || !(objectAssign.arguments().get(1) instanceof QinIrIdentifierReference reference)
                || !"SlimeTokenType".equals(reference.name())) {
            throw new IllegalStateException("Expected spread argument to stay SlimeTokenType, got " + objectAssign);
        }

        System.out.println("QinExportConstObjectSpreadSmokeTestMain passed.");
    }
}
