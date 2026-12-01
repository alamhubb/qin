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
import com.slime.ast.nodes.statements.BreakStatement;
import com.slime.ast.nodes.statements.ContinueStatement;
import com.slime.ast.nodes.statements.LabeledStatement;
import com.slime.ast.nodes.statements.StaticBlock;
import com.slime.ast.nodes.statements.SwitchStatement;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Inspects nodes in scopes where an identifier has no explicit value binding. */
final class QinLexicalBindingScanner {
    private final String name;
    private final Predicate<AstNode> stopAfter;
    private AstNode match;
    private AstNode moduleBinding;

    private QinLexicalBindingScanner(String name, Predicate<AstNode> stopAfter) {
        this.name = name;
        this.stopAfter = stopAfter;
    }

    static Identifier firstUnboundArguments(String source) {
        var scanner = new QinLexicalBindingScanner("arguments",
                node -> node instanceof Identifier identifier && "arguments".equals(identifier.name()));
        scanner.visit(new QinParserFacade().parseSource(source).requireProgram(), false);
        return (Identifier) scanner.match;
    }

    static void forEachUnbound(AstNode program, String name, Consumer<AstNode> visitor) {
        new QinLexicalBindingScanner(name, node -> {
            visitor.accept(node);
            return false;
        }).visit(program, false);
    }

    static void forEachModuleBindingReference(Program program, String name, AstNode declaration,
            Consumer<AstNode> visitor) {
        var scanner = new QinLexicalBindingScanner(name, node -> {
            visitor.accept(node);
            return false;
        });
        scanner.moduleBinding = declaration;
        for (AstNode statement : program.body()) scanner.visit(statement, false);
    }

    private void visit(AstNode node, boolean bound) {
        if (node == null || match != null) return;
        if (!bound && stopAfter.test(node)) {
            match = node;
            return;
        }
        if (node instanceof Identifier || node instanceof BreakStatement || node instanceof ContinueStatement) return;
        if (node instanceof LabeledStatement statement) {
            visit(statement.body(), bound);
            return;
        }
        if (node instanceof FunctionDeclaration function) {
            visitFunction(function.params(), function.body(),
                    inheritedByNormalFunction(bound) || function != moduleBinding && binds(function.id()));
            return;
        }
        if (node instanceof FunctionExpression function) {
            visitFunction(function.params(), function.body(), inheritedByNormalFunction(bound) || binds(function.id()));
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
        if (node instanceof StaticBlock block) {
            boolean scopeBound = bound || declaresDirectly(block.body()) || declaresVar(block);
            for (AstNode statement : block.body()) visit(statement, scopeBound);
            return;
        }
        if (node instanceof SwitchStatement statement) {
            visit(statement.discriminant(), bound);
            boolean scopeBound = bound || statement.cases().stream().anyMatch(clause -> declaresDirectly(clause.consequent()));
            for (var clause : statement.cases()) visit(clause, scopeBound);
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
            boolean classBound = bound || binds(expression.id());
            visit(expression.superClass(), classBound);
            visit(expression.body(), classBound);
            return;
        }
        // Loop-scoped declarations apply to the loop only, including its test and update.
        String kind = node.getClass().getSimpleName();
        if (kind.equals("ForStatement") || kind.equals("ForOfStatement") || kind.equals("ForInStatement")) {
            bound = bound || children(node).stream().anyMatch(this::declaresBinding);
        }
        for (AstNode child : children(node)) visit(child, bound);
    }

    private boolean inheritedByNormalFunction(boolean bound) {
        return bound && !"arguments".equals(name);
    }

    private void visitFunction(List<Pattern> parameters, AstNode body, boolean inherited) {
        boolean parameterBound = inherited || parameters.stream().anyMatch(this::binds);
        for (Pattern parameter : parameters) visitPatternInitializers(parameter, parameterBound);
        // Body var bindings are unavailable to default parameter expressions.
        visit(body, parameterBound || declaresVar(body));
    }

    private boolean binds(AstNode pattern) {
        if (pattern == null) return false;
        if (pattern instanceof Identifier identifier) return name.equals(identifier.name());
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
        if (node instanceof ExportDefaultDeclaration export) return declaresBinding(export.declaration());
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
        return children(node).stream().filter(child -> !(child instanceof StaticBlock)).anyMatch(this::declaresVar);
    }

    static AstNode firstMatchingSyntax(AstNode node, Predicate<AstNode> predicate) {
        if (node == null || predicate.test(node)) return node;
        for (AstNode child : children(node)) {
            AstNode match = firstMatchingSyntax(child, predicate);
            if (match != null) return match;
        }
        return null;
    }

    static List<AstNode> children(AstNode node) {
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
                throw new IllegalStateException("Cannot inspect lexical bindings in " + node.type(), error);
            }
        }
        return result;
    }
}
