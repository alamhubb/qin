package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves local generated facade class names are preserved as constructor owners
 * instead of being canonicalized back to their Java SDK target classes.
 */
public final class QinDeclarationIrGeneratedFacadeConstructorSmokeTestMain {
    private QinDeclarationIrGeneratedFacadeConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class __QinJavaTimeFormatDateTimeFormatter {
                  constructor(pattern) {
                    this.pattern = pattern
                  }
                }

                const formatter = new __QinJavaTimeFormatDateTimeFormatter("yyyy-MM-dd")
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        QinIrConstDeclaration formatterDeclaration = null;
        for (QinIrConstDeclaration declaration : program.declarations()) {
            if ("formatter".equals(declaration.name())) {
                formatterDeclaration = declaration;
                break;
            }
        }
        if (formatterDeclaration == null) {
            throw new IllegalStateException("Expected formatter declaration to be lowered");
        }
        if (!(formatterDeclaration.initializer() instanceof QinIrBuiltinCallExpression callExpression)) {
            throw new IllegalStateException("Expected local generated facade to lower to runtime new, got: "
                    + formatterDeclaration.initializer());
        }
        if (!"Global".equals(callExpression.receiverName()) || !"__qin_new__".equals(callExpression.methodName())) {
            throw new IllegalStateException("Unexpected runtime new call target: " + callExpression);
        }
        if (callExpression.arguments().isEmpty()
                || !(callExpression.arguments().get(0) instanceof QinIrJavaClassLiteralExpression classLiteral)) {
            throw new IllegalStateException("Expected runtime new to carry a Java class literal, got: "
                    + callExpression.arguments());
        }
        if (!"__QinJavaTimeFormatDateTimeFormatter".equals(classLiteral.typeName())) {
            throw new IllegalStateException("Generated facade type name was changed unexpectedly: "
                    + classLiteral.typeName());
        }
        if (!"__QinJavaTimeFormatDateTimeFormatter".equals(classLiteral.binaryName())) {
            throw new IllegalStateException("Generated facade binary name was canonicalized unexpectedly: "
                    + classLiteral.binaryName());
        }

        System.out.println("QinDeclarationIrGeneratedFacadeConstructorSmokeTestMain passed.");
    }
}
