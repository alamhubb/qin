package com.qin.lang.sema.esm;

import com.qin.parser.QinParserFacade;
import com.slime.ast.AstNode;
import com.slime.ast.Expression;
import com.slime.ast.Pattern;
import com.slime.ast.nodes.declarations.*;
import com.slime.ast.nodes.expressions.*;
import com.slime.ast.nodes.misc.*;
import com.slime.ast.nodes.modules.*;
import com.slime.ast.nodes.patterns.*;
import com.slime.ast.nodes.statements.BlockStatement;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;

/** Resolves explicit arguments bindings while retaining normal-function arguments boundaries. */
final class QinArgumentsBindingScanner {
    private Identifier unresolved;

    Identifier firstUnbound(String source) {
        visit(new QinParserFacade().parseSource(source).requireProgram(), false);
        return unresolved;
    }

    private void visit(AstNode node, boolean bound) {
        if (node == null || unresolved != null) return;
        if (node instanceof Identifier identifier) {
            if ("arguments".equals(identifier.name()) && !bound) unresolved = identifier;
            return;
        }
        if (node instanceof FunctionDeclaration function) {
            visitFunction(function.params(), function.body(), false);
            return;
        }
        if (node instanceof FunctionExpression function) {
            visitFunction(function.params(), function.body(), false);
            return;
        }
        if (node instanceof ArrowFunctionExpression function) {
            visitFunction(function.params(), function.body(), bound);
            return;
        }
        if (node instanceof Program program) {
            boolean scopeBound = bound || declaresDirectly(program.body()) || declaresVar(program);
            for (AstNode statement : program.body()) visit(statement, scopeBound);
            return;
        }
        if (node instanceof BlockStatement block) {
            boolean scopeBound = bound || declaresDirectly(block.body());
            for (AstNode statement : block.body()) visit(statement, scopeBound);
            return;
        }
        if (node instanceof CatchClause clause) {
            visit(clause.body(), bound || binds(clause.param()));
            return;
        }
        if (node instanceof VariableDeclarator declaration) {
            visitPatternInitializers(declaration.id(), bound);
            visit(declaration.init(), bound);
            return;
        }
        if (node instanceof ImportDeclaration) return;
        if (node instanceof MemberExpression member) {
            visit(member.object(), bound);
            if (member.computed()) visit(member.property(), bound);
            return;
        }
        if (node instanceof Property property) {
            if (property.computed()) visit(property.key(), bound);
            visit(property.value(), bound);
            return;
        }
        if (node instanceof MethodDefinition method) {
            if (method.computed()) visit(method.key(), bound);
            visit(method.value(), bound);
            return;
        }
        if (node instanceof PropertyDefinition property) {
            if (property.computed()) visit(property.key(), bound);
            visit(property.value(), bound);
            return;
        }
        if (node instanceof ExportNamedDeclaration declaration) {
            visit(declaration.declaration(), bound);
            if (declaration.source() == null) {
                for (AstNode specifier : declaration.specifiers()) {
                    if (specifier instanceof ExportSpecifier export && !export.typeOnly()) visit(export.local(), bound);
                }
            }
            return;
        }
        if (node.getClass().getSimpleName().startsWith("TS") && !(node instanceof Expression)) return;
        if (node instanceof ClassDeclaration declaration) {
            visit(declaration.superClass(), bound);
            visit(declaration.body(), bound || binds(declaration.id()));
            return;
        }
        if (node instanceof ClassExpression expression) {
            visit(expression.superClass(), bound);
            visit(expression.body(), bound || binds(expression.id()));
            return;
        }
        // Loop-scoped declarations apply to the loop only, including its test and update.
        String kind = node.getClass().getSimpleName();
        if (kind.equals("ForStatement") || kind.equals("ForOfStatement") || kind.equals("ForInStatement")) {
            bound = bound || children(node).stream().anyMatch(this::declaresBinding);
        }
        for (AstNode child : children(node)) visit(child, bound);
    }

    private void visitFunction(List<Pattern> parameters, AstNode body, boolean inherited) {
        boolean parameterBound = inherited || parameters.stream().anyMatch(this::binds);
        for (Pattern parameter : parameters) visitPatternInitializers(parameter, parameterBound);
        // Body var bindings are unavailable to default parameter expressions.
        visit(body, parameterBound || declaresVar(body));
    }

    private boolean binds(AstNode pattern) {
        if (pattern == null) return false;
        if (pattern instanceof Identifier identifier) return "arguments".equals(identifier.name());
        if (pattern instanceof AssignmentPattern assignment) return binds(assignment.left());
        if (pattern instanceof RestElement rest) return binds(rest.argument());
        if (pattern instanceof Property property) return binds(property.value());
        if (pattern instanceof ArrayPattern || pattern instanceof ObjectPattern) {
            return children(pattern).stream().anyMatch(this::binds);
        }
        return false;
    }

    private void visitPatternInitializers(AstNode pattern, boolean bound) {
        if (pattern == null || pattern instanceof Identifier) return;
        if (pattern instanceof AssignmentPattern assignment) {
            visitPatternInitializers(assignment.left(), bound);
            visit(assignment.right(), bound);
        } else if (pattern instanceof Property property) {
            if (property.computed()) visit(property.key(), bound);
            visitPatternInitializers(property.value(), bound);
        } else {
            for (AstNode child : children(pattern)) visitPatternInitializers(child, bound);
        }
    }

    private boolean declaresDirectly(List<? extends AstNode> statements) {
        return statements.stream().anyMatch(this::declaresBinding);
    }

    private boolean declaresBinding(AstNode node) {
        if (node instanceof VariableDeclaration declaration) {
            return declaration.declarations().stream().anyMatch(value -> binds(value.id()));
        }
        if (node instanceof FunctionDeclaration declaration) return binds(declaration.id());
        if (node instanceof ClassDeclaration declaration) return binds(declaration.id());
        if (node instanceof ExportNamedDeclaration export) return declaresBinding(export.declaration());
        if (node instanceof ImportDeclaration declaration) {
            if (declaration.typeOnly()) return false;
            return declaration.specifiers().stream().anyMatch(specifier -> {
                if (specifier instanceof ImportSpecifier value) return !value.typeOnly() && binds(value.local());
                if (specifier instanceof ImportDefaultSpecifier value) return binds(value.local());
                if (specifier instanceof ImportNamespaceSpecifier value) return binds(value.local());
                return false;
            });
        }
        return false;
    }

    private boolean declaresVar(AstNode node) {
        if (node == null || node instanceof FunctionDeclaration || node instanceof FunctionExpression
                || node instanceof ArrowFunctionExpression || node instanceof ClassDeclaration
                || node instanceof ClassExpression) return false;
        if (node instanceof VariableDeclaration declaration && "var".equals(declaration.kind())) {
            return declaresBinding(declaration);
        }
        return children(node).stream().anyMatch(this::declaresVar);
    }

    private List<AstNode> children(AstNode node) {
        List<AstNode> result = new ArrayList<>();
        if (node == null || !node.getClass().isRecord()) return result;
        for (RecordComponent component : node.getClass().getRecordComponents()) {
            String name = component.getName();
            if (name.equals("location") || name.equals("typeAnnotation") || name.equals("returnType")
                    || name.equals("typeParameters") || name.equals("typeArguments")
                    || name.equals("parameterMetadata")) continue;
            try {
                Object value = component.getAccessor().invoke(node);
                if (value instanceof AstNode child) result.add(child);
                else if (value instanceof List<?> items) {
                    for (Object item : items) if (item instanceof AstNode child) result.add(child);
                }
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect arguments binding in " + node.type(), error);
            }
        }
        return result;
    }
}
