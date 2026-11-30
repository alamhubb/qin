package com.qin.runtime.core;

import com.slime.ast.AstNode;
import com.slime.ast.Expression;
import com.slime.ast.nodes.expressions.AssignmentExpression;
import com.slime.ast.nodes.expressions.AwaitExpression;
import com.slime.ast.nodes.expressions.CallExpression;
import com.slime.ast.nodes.expressions.ChainExpression;
import com.slime.ast.nodes.expressions.Literal;
import com.slime.ast.nodes.expressions.LogicalExpression;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.expressions.NewExpression;
import com.slime.ast.nodes.expressions.ParenthesizedExpression;
import com.slime.ast.nodes.expressions.TaggedTemplateExpression;
import com.slime.ast.nodes.expressions.UnaryExpression;
import com.slime.ast.nodes.expressions.UpdateExpression;
import com.slime.ast.nodes.misc.Program;
import com.slime.ast.nodes.misc.Property;
import com.slime.ast.nodes.patterns.ArrayPattern;
import com.slime.ast.nodes.patterns.AssignmentPattern;
import com.slime.ast.nodes.patterns.ObjectPattern;
import com.slime.ast.nodes.patterns.RestElement;
import com.slime.ast.nodes.statements.ExpressionStatement;
import com.slime.ast.nodes.statements.ForInStatement;
import com.slime.ast.nodes.statements.ForOfStatement;
import com.slime.ast.nodes.typescript.TSAsExpression;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Normalizes absent values in emitted browser Qin expressions. */
final class QinFrontendNullValues {
    private final Set<AstNode> preserve = Collections.newSetFromMap(new IdentityHashMap<>());

    static Program lower(Program program) {
        var lowering = new QinFrontendNullValues();
        lowering.collectReferences(program);
        return (Program) QinFrontendAstRecords.rewrite(program, lowering::normalizeRead);
    }

    private void collectReferences(AstNode node) {
        switch (node) {
            case AssignmentExpression expression -> preserveReference(expression.left());
            case UpdateExpression expression -> preserveReference(expression.argument());
            case UnaryExpression expression when "delete".equals(expression.operator()) ->
                    preserveReference(expression.argument());
            case ForInStatement statement -> preserveReference(statement.left());
            case ForOfStatement statement -> preserveReference(statement.left());
            case MemberExpression expression -> preserveChain(expression.object());
            case CallExpression expression -> preserveReference(expression.callee());
            case NewExpression expression -> preserveReference(expression.callee());
            case TaggedTemplateExpression expression -> preserveReference(expression.tag());
            case ChainExpression expression -> preserveChain(expression.expression());
            case AwaitExpression expression -> preserveReference(expression.argument());
            case ExpressionStatement statement -> preserveReference(statement.expression());
            default -> { }
        }
        QinFrontendAstRecords.forEachChild(node, this::collectReferences);
    }

    private void preserveReference(AstNode node) {
        switch (node) {
            case ChainExpression expression -> {
                preserve.add(expression);
                preserveChain(expression.expression());
            }
            case ParenthesizedExpression expression -> preserveReference(expression.expression());
            case TSAsExpression expression -> preserveReference(expression.expression());
            case AssignmentPattern pattern -> preserveReference(pattern.left());
            case RestElement element -> preserveReference(element.argument());
            case ArrayPattern array -> array.elements().forEach(this::preserveReference);
            case ObjectPattern object -> object.properties().forEach(this::preserveReference);
            case Property property -> preserveReference(property.value());
            case MemberExpression expression -> preserve.add(expression);
            case CallExpression expression -> preserve.add(expression);
            case AwaitExpression expression -> preserve.add(expression);
            case null, default -> { }
        }
    }

    private void preserveChain(Expression expression) {
        // Leave arguments, computed keys and parenthesized subexpressions as value reads.
        if (expression instanceof MemberExpression || expression instanceof CallExpression) {
            preserve.add(expression);
        }
    }

    private AstNode normalizeRead(AstNode original, AstNode rewritten) {
        if (preserve.contains(original)) return rewritten;
        return switch (rewritten) {
            case MemberExpression expression -> coalesce(expression);
            case CallExpression expression -> coalesce(expression);
            case ChainExpression expression -> coalesce(expression);
            case AwaitExpression expression -> coalesce(expression);
            default -> rewritten;
        };
    }

    private Expression coalesce(Expression expression) {
        return new ParenthesizedExpression(
                new LogicalExpression("??", expression, Literal.nullLiteral(null), expression.location()),
                expression.location());
    }
}
