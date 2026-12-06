package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrCastExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;
import com.subhuti.struct.SubhutiCst;

import java.util.List;

/**
 * Proves generated TypeScript `null as SomeClass` keeps the ascribed static type
 * for generated overload resolution instead of becoming a plain null argument.
 */
public final class QinDeclarationIrTypedNullAsExpressionSmokeTestMain {
    private QinDeclarationIrTypedNullAsExpressionSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class com_slime_ast_SourceLocation {
                }

                class com_slime_ast_Expression {
                }

                class com_slime_parser_cstToAst_SlimeAstCreateUtils {
                  static createArrayExpression(elements: com_slime_ast_Expression[]): any {
                    return com_slime_parser_cstToAst_SlimeAstCreateUtils.createArrayExpression(
                      elements,
                      null as com_slime_ast_SourceLocation
                    );
                  }
                }
                """;

        QinParsedSource parsed = new QinParserFacade().parseSource(source);
        QinIrProgram program = new QinIrLowerer().lowerParsedSource(parsed);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "com_slime_parser_cstToAst_SlimeAstCreateUtils".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing create utils declaration"));
        QinIrMethodDeclaration method = declaration.methods().stream()
                .filter(candidate -> "createArrayExpression".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing createArrayExpression method"));
        if (method.bodyStatements().isEmpty()
                || !(method.bodyStatements().get(0) instanceof QinIrReturnStatement returnStatement)
                || !(returnStatement.value() instanceof QinIrStaticMethodCallExpression call)
                || call.arguments().size() != 2
                || !(call.arguments().get(1) instanceof QinIrCastExpression castExpression)
                || !"com_slime_ast_SourceLocation".equals(castExpression.typeName())) {
            throw new IllegalStateException("Expected typed null cast argument, got: "
                    + method.bodyStatements()
                    + "\nAST="
                    + QinSlimeFrontendAdapter.renderProgramAst(parsed.programAst(), source)
                    + "\nCST="
                    + renderCstSlice(parsed.cst(), 1000));
        }

        System.out.println("QinDeclarationIrTypedNullAsExpressionSmokeTestMain OK");
    }

    private static String renderCstSlice(SubhutiCst cst, int maxNodes) {
        StringBuilder builder = new StringBuilder();
        int[] remaining = new int[] { maxNodes };
        renderCstSlice(cst, builder, 0, remaining);
        if (remaining[0] == 0) {
            builder.append("\n...");
        }
        return builder.toString();
    }

    private static void renderCstSlice(
            SubhutiCst cst,
            StringBuilder builder,
            int depth,
            int[] remaining) {
        if (cst == null || remaining[0] <= 0) {
            return;
        }
        remaining[0]--;
        builder.append('\n').append("  ".repeat(Math.min(depth, 12))).append(cst.getName());
        if (cst.getValue() != null) {
            builder.append(':').append(cst.getValue());
        }
        List<SubhutiCst> children = cst.getChildren();
        if (children == null) {
            return;
        }
        for (SubhutiCst child : children) {
            if (remaining[0] <= 0) {
                return;
            }
            if (isInterestingCst(child) || depth < 40) {
                renderCstSlice(child, builder, depth + 1, remaining);
            }
        }
    }

    private static boolean isInterestingCst(SubhutiCst cst) {
        if (cst == null) {
            return false;
        }
        String name = cst.getName();
        return "Arguments".equals(name)
                || "ArgumentList".equals(name)
                || "ArgumentListItem".equals(name)
                || "Expression".equals(name)
                || "AssignmentExpression".equals(name)
                || "ConditionalExpression".equals(name)
                || "NullLiteral".equals(name)
                || "IdentifierName".equals(name)
                || "TSAsExpressionTail".equals(name)
                || "TSType".equals(name)
                || "TSTypeReference".equals(name)
                || "TSTypeName".equals(name);
    }
}
