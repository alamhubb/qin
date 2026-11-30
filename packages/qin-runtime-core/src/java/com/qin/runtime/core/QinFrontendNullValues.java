package com.qin.runtime.core;

import com.slime.ast.AstNode;
import com.slime.ast.Expression;
import com.slime.ast.Pattern;
import com.slime.ast.Statement;
import com.slime.ast.nodes.declarations.FunctionDeclaration;
import com.slime.ast.nodes.expressions.ArrowFunctionExpression;
import com.slime.ast.nodes.expressions.AssignmentExpression;
import com.slime.ast.nodes.expressions.AwaitExpression;
import com.slime.ast.nodes.expressions.CallExpression;
import com.slime.ast.nodes.expressions.ChainExpression;
import com.slime.ast.nodes.expressions.FunctionExpression;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.expressions.Literal;
import com.slime.ast.nodes.expressions.LogicalExpression;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.expressions.NewExpression;
import com.slime.ast.nodes.expressions.ParenthesizedExpression;
import com.slime.ast.nodes.expressions.TaggedTemplateExpression;
import com.slime.ast.nodes.expressions.UnaryExpression;
import com.slime.ast.nodes.expressions.UpdateExpression;
import com.slime.ast.nodes.misc.FunctionParameter;
import com.slime.ast.nodes.misc.MethodDefinition;
import com.slime.ast.nodes.misc.Program;
import com.slime.ast.nodes.misc.Property;
import com.slime.ast.nodes.patterns.ArrayPattern;
import com.slime.ast.nodes.patterns.AssignmentPattern;
import com.slime.ast.nodes.patterns.ObjectPattern;
import com.slime.ast.nodes.patterns.RestElement;
import com.slime.ast.nodes.statements.BlockStatement;
import com.slime.ast.nodes.statements.ExpressionStatement;
import com.slime.ast.nodes.statements.ForInStatement;
import com.slime.ast.nodes.statements.ForOfStatement;
import com.slime.ast.nodes.statements.ReturnStatement;
import com.slime.ast.nodes.typescript.TSAsExpression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** Normalizes absent values in emitted browser Qin expressions. */
final class QinFrontendNullValues {
    private final Set<AstNode> preserve = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<FunctionExpression> constructors = Collections.newSetFromMap(new IdentityHashMap<>());

    static Program lower(Program program) {
        var lowering = new QinFrontendNullValues();
        lowering.collectReferences(program, false);
        return (Program) QinFrontendAstRecords.rewrite(program, lowering::normalize);
    }

    private void collectReferences(AstNode node, boolean inConstructor) {
        if (node instanceof MethodDefinition method && method.value() != null
                && !method.computed() && !method.isStatic()
                && ("constructor".equals(method.kind()) || "method".equals(method.kind())
                    && (method.key() instanceof Identifier id && "constructor".equals(id.name())
                        || method.key() instanceof Literal key && "constructor".equals(key.value())))) {
            constructors.add(method.value());
        }
        boolean constructorBody = switch (node) {
            case FunctionExpression function -> constructors.contains(function);
            case FunctionDeclaration ignored -> false;
            case ArrowFunctionExpression ignored -> false;
            default -> inConstructor;
        };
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
            case ReturnStatement statement when constructorBody -> {
                preserve.add(statement);
                preserveReference(statement.argument());
            }
            default -> { }
        }
        QinFrontendAstRecords.forEachChild(node, child -> collectReferences(child, constructorBody));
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

    private AstNode normalize(AstNode original, AstNode rewritten) {
        if (preserve.contains(original)) return rewritten;
        return switch (rewritten) {
            case MemberExpression expression -> coalesce(expression);
            case CallExpression expression -> coalesce(expression);
            case ChainExpression expression -> coalesce(expression);
            case AwaitExpression expression -> coalesce(expression);
            case ReturnStatement statement when statement.argument() == null ->
                    new ReturnStatement(Literal.nullLiteral(null), statement.location());
            case FunctionDeclaration function when function.body() != null -> normalizeFunction(function);
            case FunctionExpression function when function.body() != null ->
                    normalizeFunction(function, constructors.contains(original));
            case ArrowFunctionExpression function -> normalizeFunction(function);
            default -> rewritten;
        };
    }

    private FunctionDeclaration normalizeFunction(FunctionDeclaration function) {
        var parameters = normalizeParameters(function.params(), function.parameterMetadata());
        BlockStatement body = normalizeBody(function.body(), parameters, true);
        return new FunctionDeclaration(function.id(), parameters.patterns(), parameters.metadata(), body,
                function.generator(), function.async(), function.returnType(), function.typeParameters(),
                function.declare(), function.location());
    }

    private FunctionExpression normalizeFunction(FunctionExpression function, boolean constructor) {
        var parameters = normalizeParameters(function.params(), function.parameterMetadata());
        BlockStatement body = normalizeBody(function.body(), parameters, !constructor);
        return new FunctionExpression(function.id(), parameters.patterns(), parameters.metadata(), body,
                function.generator(), function.async(), function.returnType(), function.typeParameters(),
                function.location());
    }

    private ArrowFunctionExpression normalizeFunction(ArrowFunctionExpression function) {
        var parameters = normalizeParameters(function.params(), function.parameterMetadata());
        AstNode body = function.body();
        if (function.expression() && parameters.initializers().isEmpty()) return function;
        if (function.expression()) {
            body = new BlockStatement(List.of(new ReturnStatement((Expression) body, body.location())), body.location());
        }
        body = normalizeBody((BlockStatement) body, parameters, true);
        return new ArrowFunctionExpression(parameters.patterns(), parameters.metadata(), body, function.async(),
                false, function.paramsParenthesized(), function.returnType(), function.typeParameters(), function.location());
    }

    private Parameters normalizeParameters(List<Pattern> patterns, List<FunctionParameter> metadata) {
        if (patterns.stream().anyMatch(pattern -> !(pattern instanceof Identifier || pattern instanceof RestElement
                || pattern instanceof AssignmentPattern assignment && assignment.left() instanceof Identifier))
                || metadata.stream().anyMatch(parameter -> parameter.propertyModifiers() != null)) {
            return new Parameters(patterns, metadata, List.of());
        }
        List<Pattern> emitted = new ArrayList<>(patterns);
        List<FunctionParameter> emittedMetadata = new ArrayList<>(metadata);
        List<Statement> initializers = new ArrayList<>();
        for (int index = 0; index < patterns.size(); index++) {
            Pattern pattern = patterns.get(index);
            FunctionParameter parameter = index < metadata.size() ? metadata.get(index) : null;
            if (parameter != null && parameter.pattern() != null) pattern = parameter.pattern();
            if (pattern instanceof Identifier name && !"this".equals(name.name())) {
                initializers.add(parameterDefault(name, Literal.nullLiteral(null)));
            } else if (pattern instanceof AssignmentPattern assignment && assignment.left() instanceof Identifier name) {
                initializers.add(parameterDefault(name, assignment.right()));
                Pattern replacement = new AssignmentPattern(name, Literal.nullLiteral(null), assignment.location());
                emitted.set(index, replacement);
                if (parameter != null) {
                    emittedMetadata.set(index, new FunctionParameter(replacement, parameter.decorators(),
                            parameter.typeAnnotation(), parameter.optional(), null, parameter.location()));
                }
            }
        }
        return new Parameters(emitted, emittedMetadata, initializers);
    }

    private Statement parameterDefault(Identifier name, Expression value) {
        return new ExpressionStatement(new AssignmentExpression("??=", name, value, null), null);
    }

    private BlockStatement normalizeBody(BlockStatement body, Parameters parameters, boolean appendNull) {
        List<Statement> initializers = parameters.initializers();
        List<Statement> result = new ArrayList<>(initializers.size() + body.body().size() + 1);
        int index = 0;
        // Keep directives at the beginning of the emitted function body.
        while (index < body.body().size() && body.body().get(index) instanceof ExpressionStatement directive
                && directive.expression() instanceof Literal literal && literal.value() instanceof String) {
            result.add(body.body().get(index++));
        }
        result.addAll(initializers);
        List<Statement> statements = body.body().subList(index, body.body().size());
        boolean hasLoweredDefaults = !initializers.isEmpty()
                && parameters.patterns().stream().anyMatch(AssignmentPattern.class::isInstance);
        if (hasLoweredDefaults && !statements.isEmpty()) {
            // Body lexical declarations must not shadow the enclosing values used by default expressions.
            result.add(new BlockStatement(statements, null));
        } else {
            result.addAll(statements);
        }
        if (appendNull && (result.isEmpty() || !(result.getLast() instanceof ReturnStatement))) {
            result.add(new ReturnStatement(Literal.nullLiteral(null), null));
        }
        return new BlockStatement(result, body.location());
    }

    private record Parameters(List<Pattern> patterns, List<FunctionParameter> metadata, List<Statement> initializers) {}

    private Expression coalesce(Expression expression) {
        return new ParenthesizedExpression(
                new LogicalExpression("??", expression, Literal.nullLiteral(null), expression.location()),
                expression.location());
    }
}
