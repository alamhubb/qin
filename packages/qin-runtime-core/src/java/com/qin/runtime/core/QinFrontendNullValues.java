package com.qin.runtime.core;

import com.slime.ast.AstNode;
import com.slime.ast.Expression;
import com.slime.ast.Pattern;
import com.slime.ast.Statement;
import com.slime.ast.nodes.declarations.ClassDeclaration;
import com.slime.ast.nodes.declarations.FunctionDeclaration;
import com.slime.ast.nodes.declarations.VariableDeclaration;
import com.slime.ast.nodes.expressions.ArrayExpression;
import com.slime.ast.nodes.expressions.ArrowFunctionExpression;
import com.slime.ast.nodes.expressions.AssignmentExpression;
import com.slime.ast.nodes.expressions.AwaitExpression;
import com.slime.ast.nodes.expressions.CallExpression;
import com.slime.ast.nodes.expressions.ChainExpression;
import com.slime.ast.nodes.expressions.ClassExpression;
import com.slime.ast.nodes.expressions.ConditionalExpression;
import com.slime.ast.nodes.expressions.FunctionExpression;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.expressions.Literal;
import com.slime.ast.nodes.expressions.LogicalExpression;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.expressions.NewExpression;
import com.slime.ast.nodes.expressions.ObjectExpression;
import com.slime.ast.nodes.expressions.ParenthesizedExpression;
import com.slime.ast.nodes.expressions.SequenceExpression;
import com.slime.ast.nodes.expressions.Super;
import com.slime.ast.nodes.expressions.TaggedTemplateExpression;
import com.slime.ast.nodes.expressions.ThisExpression;
import com.slime.ast.nodes.expressions.UnaryExpression;
import com.slime.ast.nodes.expressions.UpdateExpression;
import com.slime.ast.nodes.misc.ClassBody;
import com.slime.ast.nodes.misc.FunctionParameter;
import com.slime.ast.nodes.misc.MethodDefinition;
import com.slime.ast.nodes.misc.Program;
import com.slime.ast.nodes.misc.Property;
import com.slime.ast.nodes.misc.PropertyDefinition;
import com.slime.ast.nodes.misc.SpreadElement;
import com.slime.ast.nodes.misc.VariableDeclarator;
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
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** Normalizes absent values in emitted browser Qin expressions. */
final class QinFrontendNullValues {
    private final Set<AstNode> preserve = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<FunctionExpression> constructors = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<ClassBody> derivedClasses = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<String> identifiers = new HashSet<>();
    private int generatedName;

    static Program lower(Program program) {
        var lowering = new QinFrontendNullValues();
        lowering.collectReferences(program, false);
        return (Program) QinFrontendAstRecords.rewrite(program, lowering::normalize);
    }

    private void collectReferences(AstNode node, boolean inConstructor) {
        if (node instanceof ClassDeclaration declaration && declaration.superClass() != null) {
            derivedClasses.add(declaration.body());
        } else if (node instanceof ClassExpression expression && expression.superClass() != null) {
            derivedClasses.add(expression.body());
        } else if (node instanceof Identifier identifier) {
            identifiers.add(identifier.name());
        }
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
            case CallExpression expression -> {
                if (expression.callee() instanceof Super) preserve.add(expression);
                preserveReference(expression.callee());
            }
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
            case UnaryExpression unary when "void".equals(unary.operator()) ->
                    new ParenthesizedExpression(new SequenceExpression(
                            List.of(unary.argument(), Literal.nullLiteral(null)), unary.location()), unary.location());
            case ReturnStatement statement when statement.argument() == null ->
                    new ReturnStatement(Literal.nullLiteral(null), statement.location());
            case FunctionDeclaration function when function.body() != null -> normalizeFunction(function);
            case ClassBody body -> normalizeClassBody((ClassBody) original, body);
            case FunctionExpression function when function.body() != null ->
                    hasParameterProperties(function) ? function : normalizeFunction(function, constructors.contains(original));
            case ArrowFunctionExpression function -> normalizeFunction(function);
            default -> rewritten;
        };
    }

    private boolean hasParameterProperties(FunctionExpression function) {
        return function != null && function.parameterMetadata().stream()
                .anyMatch(parameter -> parameter.propertyModifiers() != null);
    }

    private ClassBody normalizeClassBody(ClassBody original, ClassBody rewritten) {
        List<AstNode> fields = new ArrayList<>();
        List<AstNode> members = new ArrayList<>();
        for (int i = 0; i < rewritten.body().size(); i++) {
            AstNode member = rewritten.body().get(i);
            if (original.body().get(i) instanceof MethodDefinition originalMethod
                    && constructors.contains(originalMethod.value())
                    && member instanceof MethodDefinition method && hasParameterProperties(method.value())) {
                member = normalizePropertyConstructor(method, fields, derivedClasses.contains(original));
            }
            members.add(member);
        }
        if (fields.isEmpty()) return rewritten;
        fields.addAll(members);
        return new ClassBody(fields, rewritten.location());
    }

    private MethodDefinition normalizePropertyConstructor(
            MethodDefinition method, List<AstNode> fields, boolean derived) {
        FunctionExpression function = method.value();
        List<FunctionParameter> metadata = new ArrayList<>();
        List<Statement> assignments = new ArrayList<>();
        for (FunctionParameter parameter : function.parameterMetadata()) {
            if (parameter.propertyModifiers() == null) {
                metadata.add(parameter);
                continue;
            }
            Pattern pattern = parameter.pattern() instanceof AssignmentPattern assignment
                    ? assignment.left() : parameter.pattern();
            if (!(pattern instanceof Identifier name)) {
                throw new IllegalArgumentException("Parameter property must bind an identifier");
            }
            fields.add(new PropertyDefinition(name, null, false, false, List.of(), null,
                    false, null, false, false, name.location()));
            assignments.add(new ExpressionStatement(new AssignmentExpression("=",
                    new MemberExpression(new ThisExpression(null), name, false, false, null), name, null), null));
            metadata.add(new FunctionParameter(parameter.pattern(), parameter.decorators(),
                    parameter.typeAnnotation(), parameter.optional(), null, parameter.location()));
        }
        Parameters parameters = normalizeParameters(function.params(), metadata);
        List<Statement> initializers = new ArrayList<>(parameters.initializers());
        BlockStatement body = function.body();
        if (derived) {
            Identifier initialize = temporaryIdentifier("__qinInitProperties");
            var initializer = new ArrowFunctionExpression(List.of(), new BlockStatement(assignments, null),
                    false, false, true, null);
            initializers.add(new VariableDeclaration("const",
                    List.of(new VariableDeclarator(initialize, initializer, null)), null));
            Set<AstNode> superCalls = Collections.newSetFromMap(new IdentityHashMap<>());
            collectConstructorSuperCalls(body, superCalls);
            body = (BlockStatement) QinFrontendAstRecords.rewrite(body, (before, after) ->
                    superCalls.contains(before) && after instanceof CallExpression call
                            ? new ParenthesizedExpression(new SequenceExpression(List.of(call,
                                    new CallExpression(initialize, List.of(), false, null),
                                    new ThisExpression(null)), call.location()), call.location()) : after);
        } else {
            initializers.addAll(assignments);
        }
        body = normalizeBody(body, new Parameters(parameters.patterns(), parameters.metadata(), initializers, parameters.separateBody()), false);
        var normalized = new FunctionExpression(function.id(), parameters.patterns(), parameters.metadata(), body,
                function.generator(), function.async(), function.returnType(), function.typeParameters(),
                function.location());
        return new MethodDefinition(method.key(), normalized, method.kind(), method.computed(), method.isStatic(),
                method.decorators(), method.accessibility(), method.override(), method.location());
    }

    private void collectConstructorSuperCalls(AstNode node, Set<AstNode> calls) {
        if (node instanceof ClassBody || node instanceof FunctionDeclaration || node instanceof FunctionExpression) return;
        if (node instanceof CallExpression call && call.callee() instanceof Super) calls.add(call);
        QinFrontendAstRecords.forEachChild(node, child -> collectConstructorSuperCalls(child, calls));
    }

    private Identifier temporaryIdentifier(String prefix) {
        String name;
        do {
            name = prefix + generatedName++;
        } while (!identifiers.add(name));
        return new Identifier(name, null);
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
        if (metadata.stream().anyMatch(parameter -> parameter.propertyModifiers() != null)
                || patterns.stream().anyMatch(pattern -> !canNormalizeParameter(pattern))) {
            return new Parameters(patterns, metadata, List.of(), false);
        }
        List<Pattern> emitted = new ArrayList<>(patterns);
        List<FunctionParameter> emittedMetadata = new ArrayList<>(metadata);
        List<Statement> initializers = new ArrayList<>();
        boolean separateBody = false;
        for (int index = 0; index < patterns.size(); index++) {
            Pattern pattern = patterns.get(index);
            FunctionParameter parameter = index < metadata.size() ? metadata.get(index) : null;
            if (parameter != null && parameter.pattern() != null) pattern = parameter.pattern();
            if (pattern instanceof Identifier name && !"this".equals(name.name())) {
                initializers.add(parameterDefault(name, Literal.nullLiteral(null)));
                continue;
            }
            Pattern replacement;
            if (pattern instanceof AssignmentPattern assignment && assignment.left() instanceof Identifier name) {
                initializers.add(parameterDefault(name, assignment.right()));
                replacement = new AssignmentPattern(name, Literal.nullLiteral(null), assignment.location());
            } else if (isParameterDestructuring(pattern)) {
                Identifier input = temporaryIdentifier("__qinParameter");
                bindParameterPattern(pattern, input, initializers);
                replacement = pattern instanceof AssignmentPattern
                        ? new AssignmentPattern(input, Literal.nullLiteral(null), pattern.location()) : input;
            } else {
                continue;
            }
            separateBody = true;
            emitted.set(index, replacement);
            if (parameter != null) {
                emittedMetadata.set(index, new FunctionParameter(replacement, parameter.decorators(),
                        parameter.typeAnnotation(), parameter.optional(), null, parameter.location()));
            }
        }
        return new Parameters(emitted, emittedMetadata, initializers, separateBody);
    }

    private boolean canNormalizeParameter(Pattern pattern) {
        return pattern instanceof Identifier || pattern instanceof RestElement
                || pattern instanceof AssignmentPattern assignment && assignment.left() instanceof Identifier
                || isParameterDestructuring(pattern);
    }

    private boolean isParameterDestructuring(Pattern pattern) {
        return switch (pattern) {
            case AssignmentPattern assignment -> isParameterDestructuring(assignment.left());
            case ObjectPattern object -> object.properties().stream().allMatch(property ->
                    property instanceof RestElement rest && rest.argument() instanceof Identifier
                            || property instanceof Property entry && entry.value() instanceof Pattern value
                            && bindableNestedPattern(value));
            case ArrayPattern array -> array.elements().stream()
                    .allMatch(element -> element == null || bindableNestedPattern(element));
            default -> false;
        };
    }

    private boolean bindableNestedPattern(Pattern pattern) {
        return pattern instanceof Identifier
                || pattern instanceof AssignmentPattern assignment && bindableNestedPattern(assignment.left())
                || pattern instanceof RestElement rest && bindableNestedPattern(rest.argument())
                || isParameterDestructuring(pattern);
    }

    private void bindParameterPattern(Pattern pattern, Expression value, List<Statement> initializers) {
        switch (pattern) {
            case Identifier name -> initializers.add(parameterBinding("let", name, coalesce(value)));
            case AssignmentPattern defaulted -> bindParameterPattern(defaulted.left(),
                    new ParenthesizedExpression(new LogicalExpression("??", value, defaulted.right(), null), null),
                    initializers);
            case ArrayPattern array -> {
                Identifier items = temporaryIdentifier("__qinItems");
                Expression iterable = new ParenthesizedExpression(new LogicalExpression("??", value,
                        new ArrayExpression(List.of(), null), null), null);
                initializers.add(parameterBinding("const", items,
                        new ArrayExpression(List.of(new SpreadElement(iterable, null)), null)));
                for (int index = 0; index < array.elements().size(); index++) {
                    Pattern element = array.elements().get(index);
                    if (element instanceof RestElement rest) {
                        var slice = new MemberExpression(items, new Identifier("slice", null), false, false, null);
                        bindParameterPattern(rest.argument(),
                                new CallExpression(slice, List.of(Literal.number(index, null)), false, null),
                                initializers);
                    } else if (element != null) {
                        bindParameterPattern(element,
                                new MemberExpression(items, Literal.number(index, null), true, false, null),
                                initializers);
                    }
                }
            }
            case ObjectPattern object -> {
                Identifier record = temporaryIdentifier("__qinObject");
                var objectValue = new ParenthesizedExpression(new LogicalExpression("??", value,
                        new ObjectExpression(List.of(), null), null), null);
                initializers.add(parameterBinding("const", record, objectValue));
                boolean hasRest = !object.properties().isEmpty() && object.properties().getLast() instanceof RestElement;
                List<Expression> consumedKeys = new ArrayList<>();
                for (AstNode node : object.properties()) {
                    if (node instanceof RestElement rest) {
                        bindParameterPattern(rest.argument(), copyRemainingProperties(record, consumedKeys), initializers);
                        continue;
                    }
                    Property property = (Property) node;
                    Expression key = (Expression) property.key();
                    boolean computed = property.computed() || !(key instanceof Identifier);
                    if (hasRest && (property.computed() || key instanceof Literal literal
                            && !(literal.value() instanceof String))) {
                        // Compute the property key once, including any user-defined conversion to a primitive.
                        Identifier computedKey = temporaryIdentifier("__qinKey");
                        Identifier carrier = temporaryIdentifier("__qinKeyCarrier");
                        initializers.add(parameterBinding("const", carrier, new ObjectExpression(List.of(
                                new Property(key, Literal.nullLiteral(null), "init", false, false, true, null)), null)));
                        initializers.add(parameterBinding("const", computedKey,
                                new MemberExpression(ownPropertyKeys(carrier), Literal.number(0, null), true, false, null)));
                        key = computedKey;
                    }
                    if (hasRest) consumedKeys.add(computed ? key : Literal.string(((Identifier) key).name(), null));
                    bindParameterPattern((Pattern) property.value(),
                            new MemberExpression(record, key, computed, false, null), initializers);
                }
            }
            default -> throw new IllegalArgumentException("Unsupported browser parameter binding " + pattern.type());
        }
    }

    private Expression copyRemainingProperties(Identifier source, List<Expression> consumedKeys) {
        Identifier key = temporaryIdentifier("__qinRestKey");
        var excluded = callMethod(new ArrayExpression(List.copyOf(consumedKeys), null), "includes", key);
        var propertyIsEnumerable = new MemberExpression(new MemberExpression(objectConstructor(),
                new Identifier("prototype", null), false, false, null),
                new Identifier("propertyIsEnumerable", null), false, false, null);
        var keep = new LogicalExpression("&&", new UnaryExpression("!", excluded, true, null),
                callMethod(propertyIsEnumerable, "call", source, key), null);
        var pair = new ArrayExpression(List.of(key, coalesce(new MemberExpression(source, key, true, false, null))), null);
        var retainedEntry = new ConditionalExpression(keep, new ArrayExpression(List.of(pair), null),
                new ArrayExpression(List.of(), null), null);
        var entries = callMethod(ownPropertyKeys(source), "flatMap",
                new ArrowFunctionExpression(List.of(key), retainedEntry, false, true, true, null));
        return callMethod(objectConstructor(), "fromEntries", entries);
    }

    private Expression ownPropertyKeys(Expression source) {
        return callMethod(callMethod(objectConstructor(), "getOwnPropertyNames", source), "concat",
                callMethod(objectConstructor(), "getOwnPropertySymbols", source));
    }

    private Expression objectConstructor() {
        // Resolve the built-in constructor even if a Qin scope declares a value named Object.
        return new MemberExpression(new ParenthesizedExpression(new ObjectExpression(List.of(), null), null),
                new Identifier("constructor", null), false, false, null);
    }

    private CallExpression callMethod(Expression receiver, String member, Expression... arguments) {
        return new CallExpression(new MemberExpression(receiver, new Identifier(member, null), false, false, null),
                List.of(arguments), false, null);
    }

    private Statement parameterBinding(String kind, Identifier name, Expression value) {
        return new VariableDeclaration(kind, List.of(new VariableDeclarator(name, value, null)), null);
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
        if (parameters.separateBody() && !statements.isEmpty()) {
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

    private record Parameters(List<Pattern> patterns, List<FunctionParameter> metadata,
            List<Statement> initializers, boolean separateBody) {}

    private Expression coalesce(Expression expression) {
        return new ParenthesizedExpression(
                new LogicalExpression("??", expression, Literal.nullLiteral(null), expression.location()),
                expression.location());
    }
}
