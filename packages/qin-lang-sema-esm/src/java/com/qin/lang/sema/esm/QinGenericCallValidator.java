package com.qin.lang.sema.esm;

import com.qin.lang.module.resolver.QinModuleGraph;
import com.qin.parser.QinParserFacade;
import com.slime.ast.AstNode;
import com.slime.ast.Expression;
import com.slime.ast.nodes.declarations.ClassDeclaration;
import com.slime.ast.nodes.declarations.FunctionDeclaration;
import com.slime.ast.nodes.declarations.VariableDeclaration;
import com.slime.ast.nodes.expressions.ArrowFunctionExpression;
import com.slime.ast.nodes.expressions.CallExpression;
import com.slime.ast.nodes.expressions.FunctionExpression;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.expressions.Literal;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.expressions.NewExpression;
import com.slime.ast.nodes.expressions.ParenthesizedExpression;
import com.slime.ast.nodes.misc.FunctionParameter;
import com.slime.ast.nodes.misc.ImportSpecifier;
import com.slime.ast.nodes.misc.MethodDefinition;
import com.slime.ast.nodes.misc.Program;
import com.slime.ast.nodes.misc.VariableDeclarator;
import com.slime.ast.nodes.modules.ExportDefaultDeclaration;
import com.slime.ast.nodes.modules.ExportNamedDeclaration;
import com.slime.ast.nodes.modules.ImportDeclaration;
import com.slime.ast.nodes.typescript.TSInterfaceDeclaration;
import com.slime.ast.nodes.typescript.TSKeywordType;
import com.slime.ast.nodes.typescript.TSTypeAliasDeclaration;
import com.slime.ast.nodes.typescript.TSTypeAnnotation;
import com.slime.ast.nodes.typescript.TSTypeParameter;
import com.slime.ast.nodes.typescript.TSTypeParameterDeclaration;
import com.slime.ast.nodes.typescript.TSTypeParameterInstantiation;
import com.slime.ast.nodes.typescript.TSTypeReference;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Rejects violations of known generic bounds before type arguments are erased. */
final class QinGenericCallValidator {
    private final Path file;
    private final Program program;
    private final Map<String, Declaration> functions = new LinkedHashMap<>();
    private final Map<String, ClassDeclaration> classes = new LinkedHashMap<>();
    private final Map<String, TSInterfaceDeclaration> interfaces = new LinkedHashMap<>();
    private final Map<String, String> javaTypes = new LinkedHashMap<>();
    private final Map<String, AstNode> typeAliases = new LinkedHashMap<>();
    private final Map<String, VariableDeclarator> moduleConstants = new LinkedHashMap<>();
    private final Set<String> checkedConstants = new HashSet<>();
    private final Map<AstNode, String> constantReferenceTypes = new IdentityHashMap<>();
    private final Map<AstNode, Set<String>> callTypeVariables = new IdentityHashMap<>();
    private boolean collectedCallTypes;

    QinGenericCallValidator(Path file, Program program) {
        this.file = file;
        this.program = program;
        for (AstNode statement : program.body()) {
            if (statement instanceof ImportDeclaration imported) collectJavaTypes(imported);
            AstNode declaration = declaration(statement);
            if (declaration instanceof FunctionDeclaration function && function.id() != null) {
                Signature signature = signature(function.typeParameters(), function.parameterMetadata());
                if (signature != null) {
                    var binding = new Declaration(function, signature);
                    functions.put(function.id().name(), binding);
                    if (statement instanceof ExportDefaultDeclaration) functions.put("default", binding);
                }
            } else if (declaration instanceof ClassDeclaration type && type.id() != null) {
                classes.put(type.id().name(), type);
                if (statement instanceof ExportDefaultDeclaration) classes.put("default", type);
            } else if (declaration instanceof TSInterfaceDeclaration type) {
                interfaces.put(type.id().name(), type);
            } else if (declaration instanceof TSTypeAliasDeclaration alias && alias.typeParameters() == null) {
                typeAliases.put(alias.id().name(), alias.typeAnnotation());
            } else if (declaration instanceof VariableDeclaration variables && "const".equals(variables.kind())) {
                for (var variable : variables.declarations()) {
                    if (!(variable.id() instanceof Identifier name)) continue;
                    moduleConstants.put(name.name(), variable);
                    Signature signature = switch (variable.init()) {
                        case ArrowFunctionExpression arrow -> signature(arrow.typeParameters(), arrow.parameterMetadata());
                        case FunctionExpression function -> signature(function.typeParameters(), function.parameterMetadata());
                        case null, default -> null;
                    };
                    if (signature != null) functions.put(name.name(), new Declaration(variable, signature));
                }
            }
        }
    }

    private void collectJavaTypes(ImportDeclaration imported) {
        String specifier = QinEsmAstBindingCollector.sourceValue(imported.source());
        if (!specifier.startsWith("java:")) return;
        String owner = specifier.substring("java:".length()).split("@", 2)[0];
        for (AstNode binding : imported.specifiers()) {
            if (binding instanceof ImportSpecifier named && named.imported() instanceof Identifier original) {
                javaTypes.put(named.local().name(), owner + "." + original.name());
            }
        }
    }

    static void validateImports(QinModuleGraph graph, QinEsmSemanticModel semanticModel,
            List<QinEsmDiagnostic> diagnostics) {
        Map<Path, String> sources = new LinkedHashMap<>();
        Map<Path, QinGenericCallValidator> parsed = new LinkedHashMap<>();
        Set<Path> genericModules = new HashSet<>();
        for (var module : graph.modules()) {
            sources.put(module.file(), module.source());
            if (module.source().contains("<") && module.source().contains(">")) genericModules.add(module.file());
        }
        if (genericModules.isEmpty()) return;
        QinEsmLinkValidator linker = new QinEsmLinkValidator();
        for (QinEsmModuleSemantic module : semanticModel.modules().values()) {
            for (QinEsmImportBinding binding : module.imports()) {
                if (binding.resolvedModule() == null || binding.kind() == QinEsmImportKind.SIDE_EFFECT) continue;
                if (binding.kind() == QinEsmImportKind.NAMESPACE) {
                    if (!sources.containsKey(binding.resolvedModule())) continue;
                    QinGenericCallValidator caller = parsedModule(binding.sourceFile(), sources, parsed);
                    caller.checkNamespaceImport(binding, semanticModel, linker, genericModules, sources, parsed, diagnostics);
                    continue;
                }
                QinEsmExportBinding target = resolveImportedValue(linker, semanticModel, binding);
                if (target == null || !genericModules.contains(target.sourceFile())) continue;
                QinGenericCallValidator owner = parsedModule(target.sourceFile(), sources, parsed);
                if (!owner.hasGenericBinding(target.localName())) continue;
                QinGenericCallValidator caller = parsedModule(binding.sourceFile(), sources, parsed);
                caller.checkImportedBinding(binding.localName(), target.localName(), owner, diagnostics);
            }
        }
    }

    private static QinEsmExportBinding resolveImportedValue(QinEsmLinkValidator linker, QinEsmSemanticModel model,
            QinEsmImportBinding initial) {
        Set<QinEsmImportBinding> visited = new HashSet<>();
        QinEsmImportBinding binding = initial;
        while (binding != null && visited.add(binding)) {
            QinEsmExportBinding target = linker.resolveValueExport(model, binding.resolvedModule(), binding.importedName());
            if (target == null) return null;
            binding = model.modules().get(target.sourceFile()).imports().stream()
                    .filter(candidate -> candidate.localName().equals(target.localName())).findFirst().orElse(null);
            if (binding == null) return target;
        }
        return null;
    }

    private static QinGenericCallValidator parsedModule(Path file, Map<Path, String> sources,
            Map<Path, QinGenericCallValidator> parsed) {
        return parsed.computeIfAbsent(file, target -> new QinGenericCallValidator(target,
                new QinParserFacade().parseSource(sources.get(target)).requireProgram()));
    }

    private boolean hasGenericBinding(String name) {
        ClassDeclaration type = classes.get(name);
        return functions.containsKey(name) || type != null && (type.typeParameters() != null || hasGenericMethod(type));
    }

    private void checkImportedBinding(String name, String sourceName, QinGenericCallValidator owner,
            List<QinEsmDiagnostic> diagnostics) {
        collectTypeScopes();
        QinLexicalBindingScanner.forEachModuleBindingReference(program, name, null, node -> {
            if (node instanceof CallExpression call && names(call.callee(), name)) {
                checkImportedFunction(name, sourceName, owner, call, diagnostics);
            } else if (node instanceof NewExpression call && names(call.callee(), name)) {
                checkImportedConstructor(name, sourceName, owner, call, diagnostics);
            }
        });
        ClassDeclaration type = owner.classes.get(sourceName);
        if (type == null || !hasGenericMethod(type)) return;
        QinLexicalBindingScanner.forEachModuleBindingReference(program, name, null, node -> {
            if (node instanceof CallExpression call && call.callee() instanceof MemberExpression member) {
                boolean staticCall = names(member.object(), name);
                boolean instanceCall = member.object() instanceof NewExpression created && names(created.callee(), name);
                if (staticCall || instanceCall) checkMethod(type, owner, member, staticCall, call, diagnostics);
            }
        });
        for (AstNode statement : program.body()) {
            if (!(declaration(statement) instanceof VariableDeclaration variables) || !"const".equals(variables.kind())) {
                continue;
            }
            for (var variable : variables.declarations()) {
                if (!(variable.id() instanceof Identifier receiver) || !(variable.init() instanceof NewExpression created)
                        || !names(created.callee(), name)) continue;
                QinLexicalBindingScanner.forEachModuleBindingReference(program, receiver.name(), variable, node -> {
                    if (node instanceof CallExpression call && call.callee() instanceof MemberExpression member
                            && names(member.object(), receiver.name())) checkMethod(type, owner, member, false, call, diagnostics);
                });
            }
        }
    }

    private void checkNamespaceImport(QinEsmImportBinding binding, QinEsmSemanticModel model, QinEsmLinkValidator linker,
            Set<Path> genericModules, Map<Path, String> sources, Map<Path, QinGenericCallValidator> parsed,
            List<QinEsmDiagnostic> diagnostics) {
        collectTypeScopes();
        QinLexicalBindingScanner.forEachModuleBindingReference(program, binding.localName(), null, node -> {
            Expression callee = switch (node) {
                case CallExpression call -> call.callee();
                case NewExpression call -> call.callee();
                default -> null;
            };
            if (!(callee instanceof MemberExpression member) || !names(member.object(), binding.localName())) return;
            String name = QinSourceSyntaxValidator.propertyName(member.property(), member.computed());
            if (name == null) return;
            QinEsmExportBinding target = linker.resolveValueExport(model, binding.resolvedModule(), name);
            if (target == null || !genericModules.contains(target.sourceFile())) return;
            QinGenericCallValidator owner = parsedModule(target.sourceFile(), sources, parsed);
            if (node instanceof CallExpression call) checkImportedFunction(name, target.localName(), owner, call, diagnostics);
            else if (node instanceof NewExpression call) checkImportedConstructor(name, target.localName(), owner, call, diagnostics);
        });
    }

    private void checkImportedFunction(String name, String sourceName, QinGenericCallValidator owner, CallExpression call,
            List<QinEsmDiagnostic> diagnostics) {
        Declaration declaration = owner.functions.get(sourceName);
        if (declaration != null) check(name, declaration.signature(), owner, call.typeParameters(),
                call.arguments(), call, diagnostics);
    }

    private void checkImportedConstructor(String name, String sourceName, QinGenericCallValidator owner, NewExpression call,
            List<QinEsmDiagnostic> diagnostics) {
        ClassDeclaration type = owner.classes.get(sourceName);
        Signature constructor = type == null ? null : owner.constructorSignature(type);
        if (constructor != null) check(name, constructor, owner, call.typeParameters(), call.arguments(), call, diagnostics);
    }

    void validate(List<QinEsmDiagnostic> diagnostics) {
        collectTypeScopes();
        functions.forEach((name, declaration) -> QinLexicalBindingScanner.forEachModuleBindingReference(
                program, name, declaration.node(), node -> {
                    if (node instanceof CallExpression call && names(call.callee(), name)) {
                        check(name, declaration.signature(), this, call.typeParameters(), call.arguments(), call, diagnostics);
                    }
                }));
        classes.forEach((name, declaration) -> {
            Signature constructor = constructorSignature(declaration);
            if (constructor == null && !hasGenericMethod(declaration)) return;
            QinLexicalBindingScanner.forEachModuleBindingReference(program, name, declaration, node -> {
                if (node instanceof NewExpression call && names(call.callee(), name) && constructor != null) {
                    check(name, constructor, this, call.typeParameters(), call.arguments(), call, diagnostics);
                } else if (node instanceof CallExpression call && call.callee() instanceof MemberExpression member) {
                    boolean staticCall = names(member.object(), name);
                    boolean instanceCall = member.object() instanceof NewExpression receiver && names(receiver.callee(), name);
                    if (staticCall || instanceCall) checkMethod(declaration, this, member, staticCall, call, diagnostics);
                }
            });
        });
        for (AstNode statement : program.body()) {
            if (!(declaration(statement) instanceof VariableDeclaration variables) || !"const".equals(variables.kind())) {
                continue;
            }
            for (var variable : variables.declarations()) {
                if (!(variable.id() instanceof Identifier name) || !(variable.init() instanceof NewExpression created)
                        || !(unwrap(created.callee()) instanceof Identifier constructor)) continue;
                ClassDeclaration owner = classes.get(constructor.name());
                if (owner == null || !hasGenericMethod(owner)) continue;
                QinLexicalBindingScanner.forEachModuleBindingReference(program, name.name(), variable, node -> {
                    if (node instanceof CallExpression call && call.callee() instanceof MemberExpression member
                            && names(member.object(), name.name())) checkMethod(owner, this, member, false, call, diagnostics);
                });
            }
        }
    }

    private Signature constructorSignature(ClassDeclaration declaration) {
        return signature(declaration.typeParameters(),
                declaration.body().body().stream().filter(MethodDefinition.class::isInstance)
                        .map(MethodDefinition.class::cast)
                        .filter(method -> method.value() != null && names(method.key(), "constructor"))
                        .findFirst().map(method -> method.value().parameterMetadata()).orElse(List.of()));
    }

    private void collectTypeScopes() {
        if (collectedCallTypes) return;
        collectCallTypeVariables(program, Set.of());
        collectedCallTypes = true;
    }

    private void collectCallTypeVariables(AstNode node, Set<String> inherited) {
        AstNode typeParameters = switch (node) {
            case FunctionDeclaration function -> function.typeParameters();
            case FunctionExpression function -> function.typeParameters();
            case ArrowFunctionExpression function -> function.typeParameters();
            case ClassDeclaration type -> type.typeParameters();
            default -> null;
        };
        Set<String> visible = inherited;
        if (typeParameters instanceof TSTypeParameterDeclaration declaration) {
            visible = new HashSet<>(inherited);
            for (AstNode parameter : declaration.params()) {
                if (parameter instanceof TSTypeParameter typeParameter) visible.add(typeParameter.name().name());
            }
        }
        if (!visible.isEmpty() && (node instanceof CallExpression || node instanceof NewExpression)) {
            callTypeVariables.put(node, visible);
        }
        for (AstNode child : QinLexicalBindingScanner.children(node)) collectCallTypeVariables(child, visible);
    }

    private boolean hasGenericMethod(ClassDeclaration type) {
        return type.body().body().stream().anyMatch(member ->
                member instanceof MethodDefinition method && method.value() != null && method.value().typeParameters() != null);
    }

    private void checkMethod(ClassDeclaration owner, QinGenericCallValidator declarationScope,
            MemberExpression member, boolean staticCall, CallExpression call,
            List<QinEsmDiagnostic> diagnostics) {
        if (member.computed() || !(member.property() instanceof Identifier name)) return;
        for (AstNode entry : owner.body().body()) {
            if (!(entry instanceof MethodDefinition method) || method.isStatic() != staticCall
                    || !names(method.key(), name.name()) || method.value() == null) continue;
            Signature signature = signature(method.value().typeParameters(), method.value().parameterMetadata());
            if (signature != null) check(owner.id().name() + "." + name.name(), signature, declarationScope,
                    call.typeParameters(), call.arguments(), call, diagnostics);
            return;
        }
    }

    private void check(String name, Signature signature, QinGenericCallValidator declarationScope,
            AstNode typeArguments, List<Expression> arguments, AstNode call,
            List<QinEsmDiagnostic> diagnostics) {
        List<AstNode> explicit = typeArguments instanceof TSTypeParameterInstantiation parameters
                ? parameters.params() : List.of();
        if (explicit.size() > signature.parameters().size()) {
            report(call, "Too many type arguments for " + name, diagnostics);
            return;
        }
        Map<String, String> bindings = new LinkedHashMap<>();
        for (int i = 0; i < signature.parameters().size(); i++) {
            TSTypeParameter parameter = signature.parameters().get(i);
            String variable = parameter.name().name();
            String bound = declarationScope.typeName(parameter.constraint(), bindings, new HashSet<>());
            if (declarationScope != this && declarationScope.isLocalType(bound)) bound = null;
            String supplied = i < explicit.size() ? explicitTypeName(explicit.get(i), call) : null;
            String inferred = null;
            for (int j = 0; j < Math.min(arguments.size(), signature.arguments().size()); j++) {
                AstNode annotation = signature.arguments().get(j).typeAnnotation();
                if (!(annotation instanceof TSTypeAnnotation wrapped)
                        || !(wrapped.typeAnnotation() instanceof TSTypeReference ref)
                        || !names(ref.typeName(), variable)) continue;
                String actual = expressionType(arguments.get(j));
                if (actual != null && bound != null && !assignable(actual, bound, new HashSet<>())) {
                    report(arguments.get(j), actual + " does not satisfy bound " + bound + " of " + variable
                            + " in " + name, diagnostics);
                    return;
                }
                if (actual != null && supplied != null && !assignable(actual, supplied, new HashSet<>())) {
                    report(arguments.get(j), actual + " is incompatible with type argument " + supplied
                            + " of " + variable + " in " + name, diagnostics);
                    return;
                }
                if (inferred == null) inferred = actual;
            }
            if (i >= explicit.size()) {
                supplied = inferred != null ? inferred
                        : declarationScope.typeName(parameter.defaultType(), bindings, new HashSet<>());
            }
            if (supplied != null && bound != null && !assignable(supplied, bound, new HashSet<>())) {
                report(call, supplied + " does not satisfy bound " + bound + " of " + variable + " in " + name,
                        diagnostics);
                return;
            }
            if (supplied != null) bindings.put(variable, supplied);
        }
    }

    private String explicitTypeName(AstNode argument, AstNode call) {
        AstNode name = argument instanceof TSTypeReference reference ? reference.typeName() : argument;
        if (name instanceof Identifier id && callTypeVariables.getOrDefault(call, Set.of()).contains(id.name())) {
            return null;
        }
        return typeName(argument, Map.of(), new HashSet<>());
    }

    private String expressionType(Expression expression) {
        AstNode node = unwrap(expression);
        if (node instanceof Identifier identifier) {
            String name = identifier.name();
            VariableDeclarator variable = moduleConstants.get(name);
            if (variable != null && checkedConstants.add(name)) {
                AstNode annotation = variable.typeAnnotation();
                if (annotation instanceof TSTypeAnnotation wrapped) annotation = wrapped.typeAnnotation();
                String type = annotation == null ? directExpressionType(variable.init())
                        : typeName(annotation, Map.of(), new HashSet<>());
                if (type != null) {
                    QinLexicalBindingScanner.forEachModuleBindingReference(program, name, variable, reference -> {
                        if (names(reference, name)) constantReferenceTypes.put(reference, type);
                    });
                }
            }
            return constantReferenceTypes.get(identifier);
        }
        return directExpressionType(node);
    }

    private String directExpressionType(AstNode expression) {
        AstNode node = unwrap(expression);
        if (node instanceof NewExpression created && unwrap(created.callee()) instanceof Identifier name) {
            return typeName(name, Map.of(), new HashSet<>());
        }
        if (!(node instanceof Literal literal)) return null;
        return switch (literal.value()) {
            case String ignored when literal.regex() == null -> "java.lang.String";
            case Number ignored -> "java.lang.Double";
            case Boolean ignored -> "java.lang.Boolean";
            case null, default -> null;
        };
    }

    private String typeName(AstNode node, Map<String, String> bindings, Set<String> aliases) {
        if (node instanceof TSKeywordType keyword) {
            return switch (keyword.keyword()) {
                case "string" -> "java.lang.String";
                case "number" -> "java.lang.Double";
                case "boolean" -> "java.lang.Boolean";
                case "object" -> "java.lang.Object";
                default -> null;
            };
        }
        if (node instanceof TSTypeReference reference) {
            if (reference.typeParameters() != null) return null;
            node = reference.typeName();
        }
        if (!(node instanceof Identifier id)) return null;
        String name = id.name();
        if (bindings.containsKey(name)) return bindings.get(name);
        if (classes.containsKey(name) || interfaces.containsKey(name)) return name;
        if (javaTypes.containsKey(name)) return javaTypes.get(name);
        return aliases.add(name) ? typeName(typeAliases.get(name), bindings, aliases) : null;
    }

    private boolean isLocalType(String name) {
        return name != null && (classes.containsKey(name) || interfaces.containsKey(name));
    }

    private boolean assignable(String source, String target, Set<String> visited) {
        if (Objects.equals(source, target) || "java.lang.Object".equals(target)) return true;
        if (!visited.add(source)) return false;
        ClassDeclaration local = classes.get(source);
        if (local != null) {
            String parent = typeName(local.superClass(), Map.of(), new HashSet<>());
            if (parent != null && assignable(parent, target, visited)) return true;
            for (AstNode implemented : local.implementsTypes()) {
                String contract = typeName(implemented, Map.of(), new HashSet<>());
                if (contract != null && assignable(contract, target, visited)) return true;
            }
            return false;
        }
        TSInterfaceDeclaration localInterface = interfaces.get(source);
        if (localInterface != null) {
            for (var ancestor : localInterface.extendsClause()) {
                String parent = typeName(ancestor.expression(), Map.of(), new HashSet<>());
                if (parent != null && assignable(parent, target, visited)) return true;
            }
            return false;
        }
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) loader = QinGenericCallValidator.class.getClassLoader();
        try {
            return Class.forName(target, false, loader).isAssignableFrom(Class.forName(source, false, loader));
        } catch (ClassNotFoundException | LinkageError unresolved) {
            return false;
        }
    }

    private void report(AstNode node, String message, List<QinEsmDiagnostic> diagnostics) {
        var start = node.location() == null ? null : node.location().start();
        diagnostics.add(new QinEsmDiagnostic("QIN_GENERIC_BOUND", message, file,
                start == null ? 1 : start.line(), start == null ? 1 : start.column()));
    }

    private Signature signature(AstNode typeParameters, List<FunctionParameter> arguments) {
        if (!(typeParameters instanceof TSTypeParameterDeclaration declaration)) return null;
        List<TSTypeParameter> params = declaration.params().stream().map(TSTypeParameter.class::cast).toList();
        return params.isEmpty() ? null : new Signature(params, arguments);
    }

    private AstNode declaration(AstNode statement) {
        return switch (statement) {
            case ExportNamedDeclaration export -> export.declaration();
            case ExportDefaultDeclaration export -> export.declaration();
            default -> statement;
        };
    }

    private boolean names(AstNode node, String name) {
        return unwrap(node) instanceof Identifier id && name.equals(id.name());
    }

    private AstNode unwrap(AstNode node) {
        while (node instanceof ParenthesizedExpression parentheses) node = parentheses.expression();
        return node;
    }

    private record Signature(List<TSTypeParameter> parameters, List<FunctionParameter> arguments) {}
    private record Declaration(AstNode node, Signature signature) {}
}
