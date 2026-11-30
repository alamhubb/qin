package com.qin.lang.sema.esm;

import com.slime.ast.AstNode;
import com.slime.ast.nodes.declarations.FunctionDeclaration;
import com.slime.ast.nodes.expressions.ArrowFunctionExpression;
import com.slime.ast.nodes.expressions.AwaitExpression;
import com.slime.ast.nodes.expressions.FunctionExpression;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.expressions.UnaryExpression;
import com.slime.ast.nodes.misc.ImportSpecifier;
import com.slime.ast.nodes.misc.ExportSpecifier;
import com.slime.ast.nodes.misc.Property;
import com.slime.ast.nodes.misc.MethodDefinition;
import com.slime.ast.nodes.misc.PropertyDefinition;
import com.slime.ast.nodes.statements.ForOfStatement;
import com.slime.ast.nodes.typescript.TSKeywordType;
import com.slime.ast.nodes.typescript.TSPropertySignature;
import com.slime.ast.nodes.typescript.TSMethodSignature;

import java.lang.reflect.RecordComponent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Validates synchronous execution and null-only values on original source ASTs. */
public final class QinSourceSyntaxValidator {
    public void validate(Path file, AstNode program) {
        List<QinEsmDiagnostic> diagnostics = diagnostics(file, program);
        if (!diagnostics.isEmpty()) {
            throw new QinEsmSemanticException(diagnostics);
        }
    }

    public List<QinEsmDiagnostic> diagnostics(Path file, AstNode program) {
        List<QinEsmDiagnostic> diagnostics = new ArrayList<>();
        visit(file, program, diagnostics);
        return diagnostics.stream().distinct().toList();
    }

    private void visit(Path file, AstNode node, List<QinEsmDiagnostic> diagnostics) {
        if (node == null) return;
        boolean async = node instanceof FunctionDeclaration declaration && declaration.async()
                || node instanceof FunctionExpression expression && expression.async()
                || node instanceof ArrowFunctionExpression arrow && arrow.async();
        if (node instanceof Identifier identifier && "undefined".equals(identifier.name())
                || node instanceof TSKeywordType keyword && "undefined".equals(keyword.keyword())) {
            addDiagnostic(file, node, "QIN_UNSUPPORTED_UNDEFINED", "Qin uses null for empty values", diagnostics);
        } else if (node instanceof UnaryExpression unary && "void".equals(unary.operator())) {
            addDiagnostic(file, node, "QIN_UNSUPPORTED_VOID_EXPRESSION",
                    "Use null for an empty value in Qin", diagnostics);
        } else if (async) {
            addDiagnostic(file, node, "QIN_UNSUPPORTED_ASYNC", "async functions are not supported in Qin", diagnostics);
        } else if (node instanceof AwaitExpression || node instanceof ForOfStatement loop && loop.await()) {
            addDiagnostic(file, node, "QIN_UNSUPPORTED_AWAIT", "await is not supported in Qin", diagnostics);
        }
        if (!node.getClass().isRecord()) return;
        for (RecordComponent component : node.getClass().getRecordComponents()) {
            String name = component.getName();
            if (name.equals("property") && node instanceof MemberExpression member && !member.computed()
                    || name.equals("key") && node instanceof Property property && !property.computed()
                    || name.equals("key") && node instanceof MethodDefinition method && !method.computed()
                    || name.equals("key") && node instanceof PropertyDefinition field && !field.computed()
                    || name.equals("key") && (node instanceof TSPropertySignature || node instanceof TSMethodSignature)
                    || name.equals("imported") && node instanceof ImportSpecifier
                    || name.equals("exported") && node instanceof ExportSpecifier) continue;
            try {
                Object value = component.getAccessor().invoke(node);
                if (value instanceof AstNode child) {
                    visit(file, child, diagnostics);
                } else if (value instanceof List<?> values) {
                    for (Object item : values) {
                        if (item instanceof AstNode child) visit(file, child, diagnostics);
                    }
                }
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect Qin syntax in " + node.type(), error);
            }
        }
    }

    private void addDiagnostic(Path file, AstNode node, String code, String message,
            List<QinEsmDiagnostic> diagnostics) {
        int line = node.location() == null ? 1 : node.location().start().line();
        int column = node.location() == null ? 1 : node.location().start().column();
        diagnostics.add(new QinEsmDiagnostic(code, message, file, line, column));
    }
}
