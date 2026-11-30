package com.qin.runtime.core;

import com.qin.lang.module.resolver.QinEsmSpecifierResolver;
import com.qin.lang.sema.esm.QinEsmExportKind;
import com.qin.lang.sema.esm.QinEsmImportKind;
import com.qin.lang.sema.esm.QinEsmModuleBindings;
import com.qin.parser.QinParserFacade;
import com.slime.ast.AstNode;
import com.slime.ast.Expression;
import com.slime.ast.Pattern;
import com.slime.ast.nodes.declarations.ClassDeclaration;
import com.slime.ast.nodes.declarations.FunctionDeclaration;
import com.slime.ast.nodes.declarations.VariableDeclaration;
import com.slime.ast.nodes.expressions.*;
import com.slime.ast.nodes.misc.*;
import com.slime.ast.nodes.modules.ExportDefaultDeclaration;
import com.slime.ast.nodes.modules.ExportNamedDeclaration;
import com.slime.ast.nodes.patterns.*;
import com.slime.ast.nodes.statements.*;
import com.slime.ast.nodes.typescript.TSAsExpression;
import com.slime.ast.nodes.typescript.TSTypeAnnotation;
import com.slime.ast.nodes.typescript.TSTypeParameterInstantiation;
import com.slime.ast.nodes.typescript.TSTypeReference;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Lowers direct-style calls at the browser boundary, before either JS or TS emission. */
final class QinFrontendSuspension {
    record Result(Program program, List<Path> dependencies) {}

    private final Path root;
    private final QinEsmSpecifierResolver resolver;
    private final Map<Path, Module> modules = new LinkedHashMap<>();
    private final Map<AstNode, Function> functions = new IdentityHashMap<>();
    private final List<Invocation> invocations = new ArrayList<>();
    private final Set<AstNode> waits = Collections.newSetFromMap(new IdentityHashMap<>());

    private QinFrontendSuspension(Path root) {
        this.root = root.toAbsolutePath().normalize();
        resolver = new QinEsmSpecifierResolver(this.root);
    }

    static Result lower(Path root, Path file, Program program) throws IOException {
        var analysis = new QinFrontendSuspension(root);
        Module entry = analysis.addModule(file.toAbsolutePath().normalize(), program, Map.of());
        analysis.loadImports(entry);
        List<Path> dependencies = analysis.modules.keySet().stream().filter(path -> !path.equals(entry.file)).toList();
        if (analysis.modules.values().stream().noneMatch(module -> !module.controllers.isEmpty())) {
            return new Result(program, dependencies);
        }
        for (Module module : analysis.modules.values()) {
            if (module.program != null) {
                analysis.declareAll(module.program.body(), module.scope);
                analysis.scan(module.program, module.scope, null, null, false);
            }
        }
        analysis.inferSuspension();
        if (analysis.waits.isEmpty()) return new Result(program, dependencies);
        return new Result((Program) QinFrontendAstRecords.rewrite(program, analysis::rewrite), dependencies);
    }

    private Module addModule(Path path, Program program, Map<String, Set<String>> controllers) {
        var module = new Module(path, program, controllers);
        modules.put(path, module);
        return module;
    }

    private void loadImports(Module module) throws IOException {
        for (var binding : module.bindings.imports()) {
            if (binding.kind() != QinEsmImportKind.SIDE_EFFECT) loadDependency(module, binding.moduleSpecifier());
        }
        for (var binding : module.bindings.exports()) {
            if (!binding.typeOnly() && binding.moduleSpecifier() != null) loadDependency(module, binding.moduleSpecifier());
        }
    }

    private void loadDependency(Module importer, String specifier) throws IOException {
        if (importer.dependencies.containsKey(specifier)) return;
        // Package and Vite virtual imports belong to the JS interop boundary.
        if (!(specifier.startsWith("./") || specifier.startsWith("../") || specifier.startsWith("/"))
                || specifier.indexOf('?') >= 0 || specifier.indexOf('#') >= 0) return;
        String leaf = specifier.substring(specifier.lastIndexOf('/') + 1);
        if (leaf.contains(".") && !leaf.endsWith(".qin")) return;
        Path file;
        try {
            file = resolver.resolveModule(importer.file, specifier);
        } catch (IllegalArgumentException unresolved) {
            // Vite owns unresolved imports and can resolve aliases or report its normal diagnostic.
            return;
        }
        if (file == null || !file.getFileName().toString().endsWith(".qin")) return;
        importer.dependencies.put(specifier, file);
        if (modules.containsKey(file)) return;
        String source = Files.readString(file, StandardCharsets.UTF_8);
        var controllers = QinFrontendEsmService.browserControllerEndpoints(root, file, source);
        if (!controllers.isEmpty()) {
            addModule(file, null, controllers);
        } else {
            if (QinFrontendEsmService.isUnifiedAppEntry(root, file, source)) {
                source = QinFrontendEsmService.frontendSourceFromUnifiedAppEntry(source);
            }
            loadImports(addModule(file, new QinParserFacade().parseProgram(source), Map.of()));
        }
    }

    private void declareAll(List<? extends AstNode> statements, Scope scope) {
        for (AstNode statement : statements) {
            switch (statement) {
                case ExportNamedDeclaration export -> declare(export.declaration(), scope);
                case ExportDefaultDeclaration export -> declare(export.declaration(), scope);
                default -> declare(statement, scope);
            }
        }
    }

    private void declare(AstNode statement, Scope scope) {
        switch (statement) {
            case FunctionDeclaration function when function.id() != null && function.body() != null ->
                    scope.locals.put(function.id().name(), function);
            case ClassDeclaration type when type.id() != null -> scope.locals.put(type.id().name(), null);
            case VariableDeclaration declaration when !declaration.declare() -> {
                for (VariableDeclarator variable : declaration.declarations()) {
                    Scope owner = "var".equals(declaration.kind()) ? scope.varScope : scope;
                    declarePattern(variable.id(), owner);
                    if ("const".equals(declaration.kind()) && variable.id() instanceof Identifier name) {
                        owner.locals.put(name.name(), variable.init());
                    }
                }
            }
            case null, default -> { }
        }
    }

    private void declarePattern(AstNode pattern, Scope scope) {
        switch (pattern) {
            case Identifier name -> scope.locals.put(name.name(), null);
            case AssignmentPattern assignment -> declarePattern(assignment.left(), scope);
            case RestElement rest -> declarePattern(rest.argument(), scope);
            case ArrayPattern array -> array.elements().forEach(element -> declarePattern(element, scope));
            case ObjectPattern object -> object.properties().forEach(property -> declarePattern(property, scope));
            case Property property -> declarePattern(property.value(), scope);
            case null, default -> { }
        }
    }

    private void scan(AstNode node, Scope scope, Function owner, String forbidden, boolean alreadyAwaited) {
        if (node == null) return;
        switch (node) {
            case Program program -> scanAll(program.body(), scope, owner, forbidden);
            case BlockStatement block -> scanBlock(block.body(), new Scope(scope, false), owner, forbidden);
            case FunctionDeclaration function -> scanFunction(function, function.params(), function.body(), function.id(),
                    function.async(), function.generator() ? "a generator" : null, scope);
            case FunctionExpression function -> scanFunctionExpression(function, null, scope);
            case ArrowFunctionExpression function -> scanFunction(function, function.params(), function.body(), null,
                    function.async(), null, scope);
            case CatchClause clause -> {
                var local = new Scope(scope, false);
                declarePattern(clause.param(), local);
                scan(clause.body(), local, owner, forbidden, false);
            }
            case ForStatement loop -> scanLoop(loop, loop.init(), scope, owner, forbidden);
            case ForInStatement loop -> scanLoop(loop, loop.left(), scope, owner, forbidden);
            case ForOfStatement loop -> scanLoop(loop, loop.left(), scope, owner, forbidden);
            case SwitchStatement statement -> {
                scan(statement.discriminant(), scope, owner, forbidden, false);
                var local = new Scope(scope, false);
                statement.cases().forEach(branch -> declareAll(branch.consequent(), local));
                scanAll(statement.cases(), local, owner, forbidden);
            }
            case AwaitExpression await -> scan(await.argument(), scope, owner, forbidden, true);
            case ParenthesizedExpression parens -> scan(parens.expression(), scope, owner, forbidden, alreadyAwaited);
            case ChainExpression chain -> scan(chain.expression(), scope, owner, forbidden, alreadyAwaited);
            case TSAsExpression cast -> scan(cast.expression(), scope, owner, forbidden, alreadyAwaited);
            case CallExpression call -> {
                invocations.add(new Invocation(call, scope, owner, forbidden, alreadyAwaited));
                scanChildren(call, scope, owner, forbidden);
            }
            case MethodDefinition method -> {
                if (method.computed()) scan(method.key(), scope, owner, forbidden, false);
                if (method.value() != null) {
                    String constraint = switch (method.kind()) {
                        case "constructor" -> "a constructor";
                        case "get", "set" -> "an accessor";
                        default -> null;
                    };
                    scanFunctionExpression(method.value(), constraint, scope);
                }
            }
            case Property property when ("get".equals(property.kind()) || "set".equals(property.kind()))
                    && property.value() instanceof FunctionExpression function -> {
                if (property.computed()) scan(property.key(), scope, owner, forbidden, false);
                scanFunctionExpression(function, "an accessor", scope);
            }
            case PropertyDefinition field -> {
                if (field.computed()) scan(field.key(), scope, owner, forbidden, false);
                scan(field.value(), scope, owner, "a class field initializer", false);
            }
            case StaticBlock block -> scanBlock(block.body(), new Scope(scope, true), owner, "a class static block");
            case Decorator decorator -> scanChildren(decorator, scope, owner, "a decorator");
            default -> scanChildren(node, scope, owner, forbidden);
        }
    }

    private void scanChildren(AstNode node, Scope scope, Function owner, String forbidden) {
        QinFrontendAstRecords.forEachChild(node, child -> scan(child, scope, owner, forbidden, false));
    }

    private void scanAll(List<? extends AstNode> nodes, Scope scope, Function owner, String forbidden) {
        nodes.forEach(node -> scan(node, scope, owner, forbidden, false));
    }

    private void scanBlock(List<? extends AstNode> body, Scope scope, Function owner, String forbidden) {
        declareAll(body, scope);
        scanAll(body, scope, owner, forbidden);
    }

    private void scanLoop(AstNode loop, AstNode head, Scope scope, Function owner, String forbidden) {
        var local = new Scope(scope, false);
        declare(head, local);
        scanChildren(loop, local, owner, forbidden);
    }

    private void scanFunctionExpression(FunctionExpression function, String forbidden, Scope scope) {
        scanFunction(function, function.params(), function.body(), function.id(), function.async(),
                function.generator() ? "a generator" : forbidden, scope);
    }

    private void scanFunction(AstNode node, List<Pattern> parameters, AstNode body, Identifier name,
                              boolean explicitAsync, String forbidden, Scope enclosing) {
        var function = new Function(explicitAsync);
        functions.put(node, function);
        var scope = new Scope(enclosing, true);
        if (name != null) scope.locals.put(name.name(), node);
        for (Pattern parameter : parameters) declarePattern(parameter, scope);
        scanAll(parameters, scope, function, "a parameter initializer");
        if (body instanceof BlockStatement block) {
            scanBlock(block.body(), new Scope(scope, false), function, forbidden);
        } else {
            scan(body, scope, function, forbidden, false);
        }
    }

    private Object resolve(AstNode expression, Scope scope, Set<Lookup> seen) {
        if (functions.containsKey(expression)) return functions.get(expression);
        return switch (expression) {
            case ArrayExpression array -> Symbol.ARRAY;
            case Identifier name -> resolveName(scope, name.name(), seen);
            case MemberExpression member -> {
                Object receiver = resolve(member.object(), scope, seen);
                String name = memberName(member);
                if (receiver instanceof Controller controller) {
                    if (name != null && controller.methods.contains(name)) yield Symbol.RPC;
                    yield new UnmappedEndpoint(controller.name, name);
                }
                if (receiver == Symbol.VUE && "computed".equals(name)) yield Symbol.VUE_COMPUTED;
                if (receiver instanceof Module namespace && name != null) yield resolveExport(namespace, name, seen);
                yield null;
            }
            case ParenthesizedExpression parens -> resolve(parens.expression(), scope, seen);
            case TSAsExpression cast -> resolve(cast.expression(), scope, seen);
            case ChainExpression chain -> resolve(chain.expression(), scope, seen);
            case null, default -> null;
        };
    }

    private Object resolveName(Scope scope, String name, Set<Lookup> seen) {
        var key = new Lookup(scope, name);
        if (!seen.add(key)) return null;
        try {
            if (scope.locals.containsKey(name)) return resolve(scope.locals.get(name), scope, seen);
            if (scope.parent != null) return resolveName(scope.parent, name, seen);
            var binding = scope.module.imports.get(name);
            if (binding == null) return null;
            if ("vue".equals(binding.moduleSpecifier()) || "js:vue".equals(binding.moduleSpecifier())) {
                if (binding.kind() == QinEsmImportKind.NAMESPACE) return Symbol.VUE;
                if ("computed".equals(binding.importedName())) return Symbol.VUE_COMPUTED;
            }
            Module module = dependency(scope.module, binding.moduleSpecifier());
            return binding.kind() == QinEsmImportKind.NAMESPACE ? module : resolveExport(module, binding.importedName(), seen);
        } finally {
            seen.remove(key);
        }
    }

    private Object resolveExport(Module module, String name, Set<Lookup> seen) {
        if (module == null) return null;
        Set<String> methods = module.controllers.get(name);
        if (methods != null) return new Controller(name, methods);
        var key = new Lookup(module, name);
        if (!seen.add(key)) return null;
        try {
            for (var binding : module.bindings.exports()) {
                if (binding.typeOnly() || !name.equals(binding.exportName())) continue;
                return switch (binding.kind()) {
                    case LOCAL_NAMED -> resolveName(module.scope, binding.localName(), seen);
                    case LOCAL_DEFAULT -> resolve(defaultExport(module), module.scope, seen);
                    case RE_EXPORT_NAMED -> resolveExport(dependency(module, binding.moduleSpecifier()), binding.localName(), seen);
                    case RE_EXPORT_NAMESPACE -> dependency(module, binding.moduleSpecifier());
                    case RE_EXPORT_ALL -> null;
                };
            }
            if ("default".equals(name)) return null;
            for (var binding : module.bindings.exports()) {
                if (!binding.typeOnly() && binding.kind() == QinEsmExportKind.RE_EXPORT_ALL) {
                    Object target = resolveExport(dependency(module, binding.moduleSpecifier()), name, seen);
                    if (target != null) return target;
                }
            }
            return null;
        } finally {
            seen.remove(key);
        }
    }

    private AstNode defaultExport(Module module) {
        for (AstNode statement : module.program.body()) {
            if (statement instanceof ExportDefaultDeclaration export) return export.declaration();
        }
        return null;
    }

    private Module dependency(Module module, String specifier) {
        return modules.get(module.dependencies.get(specifier));
    }

    private void inferSuspension() {
        var callers = new IdentityHashMap<Function, List<Invocation>>();
        var pending = new ArrayDeque<Invocation>();
        var computed = Collections.newSetFromMap(new IdentityHashMap<CallExpression, Boolean>());
        for (Invocation invocation : invocations) {
            Object target = resolve(invocation.call.callee(), invocation.scope, new HashSet<>());
            if (target instanceof UnmappedEndpoint endpoint) {
                String name = endpoint.name == null ? endpoint.controller + "[dynamic member]" : endpoint.controller + "." + endpoint.name;
                fail(invocation, "No statically mapped browser endpoint for " + name);
            }
            if (target == Symbol.RPC) pending.add(invocation);
            if (target == Symbol.VUE_COMPUTED) computed.add(invocation.call);
            if (target instanceof Function function && !function.explicitAsync) {
                callers.computeIfAbsent(function, key -> new ArrayList<>()).add(invocation);
            }
        }
        while (!pending.isEmpty()) {
            Invocation invocation = pending.removeFirst();
            if (invocation.alreadyAwaited) continue;
            if (invocation.forbidden != null) fail(invocation, "A Qin call that suspends cannot appear in " + invocation.forbidden);
            waits.add(invocation.call);
            Function owner = invocation.owner;
            if (owner != null && !owner.explicitAsync && !owner.inferredAsync) {
                owner.inferredAsync = true;
                pending.addAll(callers.getOrDefault(owner, List.of()));
            }
        }
        for (Invocation invocation : invocations) checkImmediateCallback(invocation, computed.contains(invocation.call));
    }

    private void checkImmediateCallback(Invocation invocation, boolean vueComputed) {
        if (invocation.call.arguments().isEmpty()) return;
        String name = vueComputed ? "computed" : null;
        if (name == null && invocation.call.callee() instanceof MemberExpression member) {
            String memberName = memberName(member);
            if (memberName != null && IMMEDIATE_CALLBACK_METHODS.contains(memberName)
                    && resolve(member.object(), invocation.scope, new HashSet<>()) == Symbol.ARRAY) {
                name = memberName;
            }
        }
        if (name == null) return;
        Object callback = resolve(invocation.call.arguments().getFirst(), invocation.scope, new HashSet<>());
        if (callback instanceof Function function && function.inferredAsync || callback == Symbol.RPC) {
            fail(invocation, "A Qin call that suspends cannot be used as a synchronous " + name + " callback");
        }
    }

    private static final Set<String> IMMEDIATE_CALLBACK_METHODS = Set.of("map", "flatMap", "filter", "find", "findIndex",
            "findLast", "findLastIndex", "some", "every", "reduce", "reduceRight", "sort", "toSorted", "forEach");

    private static String memberName(MemberExpression member) {
        if (!member.computed() && member.property() instanceof Identifier name) return name.name();
        if (member.computed() && member.property() instanceof Literal literal && literal.value() instanceof String name) return name;
        return null;
    }

    private static void fail(Invocation invocation, String message) {
        var location = invocation.call.location();
        String position = location == null ? "" : ":" + location.start().line() + ":" + location.start().column();
        throw new IllegalArgumentException(invocation.scope.module.file + position + ": " + message);
    }

    private AstNode rewrite(AstNode original, AstNode rewritten) {
        if (waits.contains(original)) {
            return new ParenthesizedExpression(new AwaitExpression((Expression) rewritten, null), null);
        }
        Function function = functions.get(original);
        if (function == null || !function.inferredAsync) return rewritten;
        return switch (rewritten) {
            case FunctionDeclaration fn -> new FunctionDeclaration(fn.id(), fn.params(), fn.parameterMetadata(), fn.body(),
                    fn.generator(), true, promiseReturn(fn.returnType()), fn.typeParameters(), fn.declare(), fn.location());
            case FunctionExpression fn -> new FunctionExpression(fn.id(), fn.params(), fn.parameterMetadata(), fn.body(),
                    fn.generator(), true, promiseReturn(fn.returnType()), fn.typeParameters(), fn.location());
            case ArrowFunctionExpression fn -> new ArrowFunctionExpression(fn.params(), fn.parameterMetadata(), fn.body(),
                    true, fn.expression(), fn.paramsParenthesized(), promiseReturn(fn.returnType()), fn.typeParameters(), fn.location());
            default -> throw new IllegalStateException("Unexpected Qin function node: " + rewritten.type());
        };
    }

    private static AstNode promiseReturn(AstNode node) {
        if (!(node instanceof TSTypeAnnotation annotation)) return node;
        var arguments = new TSTypeParameterInstantiation(List.of(annotation.typeAnnotation()), null);
        return new TSTypeAnnotation(new TSTypeReference(new Identifier("Promise", null), arguments, null), annotation.location());
    }

    private enum Symbol { RPC, ARRAY, VUE, VUE_COMPUTED }
    private record Controller(String name, Set<String> methods) {}
    private record UnmappedEndpoint(String controller, String name) {}
    private record Lookup(Object owner, String name) {}
    private record Invocation(CallExpression call, Scope scope, Function owner, String forbidden, boolean alreadyAwaited) {}

    private static final class Function {
        final boolean explicitAsync;
        boolean inferredAsync;

        Function(boolean explicitAsync) { this.explicitAsync = explicitAsync; }
    }

    private static final class Scope {
        final Scope parent;
        final Scope varScope;
        final Module module;
        final Map<String, AstNode> locals = new HashMap<>();

        Scope(Module module) {
            this.parent = null;
            this.varScope = this;
            this.module = module;
        }

        Scope(Scope parent, boolean functionScope) {
            this.parent = parent;
            this.varScope = functionScope ? this : parent.varScope;
            this.module = parent.module;
        }
    }

    private static final class Module {
        final Path file;
        final Program program;
        final Map<String, Set<String>> controllers;
        final Scope scope = new Scope(this);
        final Map<String, Path> dependencies = new HashMap<>();
        final Map<String, QinEsmModuleBindings.Import> imports = new HashMap<>();
        final QinEsmModuleBindings bindings;

        Module(Path file, Program program, Map<String, Set<String>> controllers) {
            this.file = file;
            this.program = program;
            this.controllers = controllers;
            bindings = program != null ? QinEsmModuleBindings.fromProgram(program) : QinEsmModuleBindings.EMPTY;
            for (var binding : bindings.imports()) {
                if (binding.kind() != QinEsmImportKind.SIDE_EFFECT) imports.put(binding.localName(), binding);
            }
        }
    }
}
