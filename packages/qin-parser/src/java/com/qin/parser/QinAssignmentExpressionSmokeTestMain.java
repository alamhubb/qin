package com.qin.parser;

import com.slime.ast.AstNode;
import com.slime.ast.Expression;
import com.slime.ast.nodes.expressions.AssignmentExpression;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.misc.Program;
import com.slime.ast.nodes.statements.ExpressionStatement;

import java.util.List;

public final class QinAssignmentExpressionSmokeTestMain {
    private QinAssignmentExpressionSmokeTestMain() {
    }

    public static void main(String[] args) {
        Program program = new QinParserFacade().parseProgram("""
                const holder = {};
                holder.value = 1;
                holder.value = holder.value + 1;
                """);

        List<AstNode> body = program.body();
        require(body.size() >= 3, "program body");

        ExpressionStatement firstAssignment = asExpressionStatement(body.get(1));
        ExpressionStatement secondAssignment = asExpressionStatement(body.get(2));

        assertAssignment(firstAssignment.expression(), "value");
        assertAssignment(secondAssignment.expression(), "value");

        System.out.println("QinAssignmentExpressionSmokeTestMain OK");
    }

    private static void assertAssignment(Expression expression, String propertyName) {
        if (!(expression instanceof AssignmentExpression assignmentExpression)) {
            throw new IllegalStateException("Expected AssignmentExpression, got "
                    + expression.getClass().getSimpleName());
        }
        if (!"=".equals(assignmentExpression.operator())) {
            throw new IllegalStateException("Expected '=' operator, got " + assignmentExpression.operator());
        }
        if (!(assignmentExpression.left() instanceof MemberExpression memberExpression)) {
            throw new IllegalStateException("Expected MemberExpression left side, got "
                    + assignmentExpression.left().getClass().getSimpleName());
        }
        if (!(memberExpression.property() instanceof Identifier identifier)) {
            throw new IllegalStateException("Expected Identifier member property, got "
                    + memberExpression.property().getClass().getSimpleName());
        }
        if (!propertyName.equals(identifier.name())) {
            throw new IllegalStateException("Expected member property " + propertyName
                    + ", got " + identifier.name());
        }
    }

    private static ExpressionStatement asExpressionStatement(AstNode node) {
        if (!(node instanceof ExpressionStatement expressionStatement)) {
            throw new IllegalStateException("Expected ExpressionStatement, got " + node.getClass().getSimpleName());
        }
        return expressionStatement;
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
