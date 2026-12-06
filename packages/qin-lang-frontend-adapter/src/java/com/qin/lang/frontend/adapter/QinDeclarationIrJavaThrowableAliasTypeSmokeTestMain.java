package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;

/**
 * Proves generated Java SDK throwable facade type annotations lower back to
 * their static JVM owner instead of Object/any.
 */
public final class QinDeclarationIrJavaThrowableAliasTypeSmokeTestMain {
    private QinDeclarationIrJavaThrowableAliasTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                import { __QinJavaLangUnsupportedOperationException } from "@qin/java-sdk-js";

                class ThrowableAliasProbe {
                  message(cause: __QinJavaLangUnsupportedOperationException): string {
                    return cause.getMessage();
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "ThrowableAliasProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing ThrowableAliasProbe declaration"));
        QinIrMethodDeclaration method = declaration.methods().stream()
                .filter(candidate -> "message".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing message method"));
        if (method.bodyStatements().size() != 1
                || !(method.bodyStatements().get(0) instanceof QinIrReturnStatement returnStatement)
                || !(returnStatement.value() instanceof QinIrInstanceMethodCallExpression call)
                || !"java.lang.UnsupportedOperationException".equals(call.ownerBinaryName())) {
            throw new IllegalStateException("Expected cause.getMessage to use UnsupportedOperationException owner, got "
                    + method.bodyStatements());
        }

        System.out.println("QinDeclarationIrJavaThrowableAliasTypeSmokeTestMain passed.");
    }
}
