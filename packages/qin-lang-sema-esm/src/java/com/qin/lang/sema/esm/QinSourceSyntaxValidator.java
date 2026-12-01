package com.qin.lang.sema.esm;

import com.qin.lang.runtime.JavaEsmRegExp;
import com.slime.ast.AstNode;
import com.slime.ast.nodes.declarations.FunctionDeclaration;
import com.slime.ast.nodes.expressions.ArrowFunctionExpression;
import com.slime.ast.nodes.expressions.AwaitExpression;
import com.slime.ast.nodes.expressions.BinaryExpression;
import com.slime.ast.nodes.expressions.CallExpression;
import com.slime.ast.nodes.expressions.FunctionExpression;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.expressions.Literal;
import com.slime.ast.nodes.expressions.MemberExpression;
import com.slime.ast.nodes.expressions.NewExpression;
import com.slime.ast.nodes.expressions.ObjectExpression;
import com.slime.ast.nodes.expressions.ParenthesizedExpression;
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
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Validates Qin source rules and JVM-only restrictions on the original AST. */
public final class QinSourceSyntaxValidator {
    private static final java.util.regex.Pattern IDENTIFIER_KEY_ESCAPE = java.util.regex.Pattern.compile(
            "\\\\(?:u(?:\\{([0-9a-fA-F]{1,6})}|([0-9a-fA-F]{4}))|x([0-9a-fA-F]{2}))");
    private static final Set<String> BROWSER_GLOBALS = Set.of(
            "window", "document", "navigator", "localStorage", "sessionStorage", "indexedDB",
            "fetch", "Request", "Response", "AbortController", "WebSocket",
            "Worker", "SharedWorker", "OffscreenCanvas", "HTMLCanvasElement",
            "requestAnimationFrame", "cancelAnimationFrame", "setTimeout", "clearTimeout",
            "setInterval", "clearInterval", "queueMicrotask");

    static boolean hasJvmGlobalCandidate(String source) {
        return source.contains("RegExp") || source.contains("Promise") || source.contains("globalThis")
                || source.contains("definePropert") || source.contains("\\u")
                || BROWSER_GLOBALS.stream().anyMatch(source::contains);
    }

    public void validate(Path file, AstNode program) {
        List<QinEsmDiagnostic> diagnostics = diagnostics(file, program);
        if (!diagnostics.isEmpty()) {
            throw new QinEsmSemanticException(diagnostics);
        }
    }

    public void validateFrontend(Path file, AstNode program) {
        List<QinEsmDiagnostic> diagnostics = diagnostics(file, program, false, true);
        if (!diagnostics.isEmpty()) {
            throw new QinEsmSemanticException(diagnostics);
        }
    }

    public List<QinEsmDiagnostic> diagnostics(Path file, AstNode program) {
        return diagnostics(file, program, false);
    }

    List<QinEsmDiagnostic> diagnostics(Path file, AstNode program, boolean jvm) {
        return diagnostics(file, program, jvm, false);
    }

    private List<QinEsmDiagnostic> diagnostics(Path file, AstNode program, boolean jvm, boolean allowAsync) {
        List<QinEsmDiagnostic> diagnostics = new ArrayList<>();
        Set<String> jvmGlobals = jvm ? new LinkedHashSet<>() : null;
        visit(file, program, diagnostics, jvmGlobals, allowAsync);
        if (jvm) {
            for (String name : jvmGlobals) {
                if ("globalThis".equals(name)) {
                    validateGlobalNamespace(file, program, diagnostics);
                } else {
                    QinLexicalBindingScanner.forEachUnbound(program, name,
                            node -> validateJvmGlobalUse(file, name, node, diagnostics));
                }
            }
        }
        return diagnostics.stream().distinct().toList();
    }

    private void visit(Path file, AstNode node, List<QinEsmDiagnostic> diagnostics, Set<String> jvmGlobals,
            boolean allowAsync) {
        if (node == null) return;
        if (jvmGlobals != null && node instanceof Identifier identifier && isJvmGlobalCandidate(identifier.name())) {
            jvmGlobals.add(identifier.name());
        } else if (jvmGlobals != null && descriptorMethod(node) != null) {
            jvmGlobals.add("Object");
        }
        boolean async = node instanceof FunctionDeclaration declaration && declaration.async()
                || node instanceof FunctionExpression expression && expression.async()
                || node instanceof ArrowFunctionExpression arrow && arrow.async();
        if (node instanceof Identifier identifier && "undefined".equals(identifier.name())
                || node instanceof TSKeywordType keyword && "undefined".equals(keyword.keyword())) {
            addDiagnostic(file, node, "QIN_UNSUPPORTED_UNDEFINED", "Qin uses null for empty values", diagnostics);
        } else if (async && !allowAsync) {
            addDiagnostic(file, node, "QIN_UNSUPPORTED_ASYNC", "async functions are not supported in Qin", diagnostics);
        } else if (!allowAsync && (node instanceof AwaitExpression || node instanceof ForOfStatement loop && loop.await())) {
            addDiagnostic(file, node, "QIN_UNSUPPORTED_AWAIT", "await is not supported in Qin", diagnostics);
        } else if (jvmGlobals != null && node instanceof Literal literal && literal.regex() != null) {
            validateRegExpLiteral(file, literal, diagnostics);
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
                    visit(file, child, diagnostics, jvmGlobals, allowAsync);
                } else if (value instanceof List<?> values) {
                    for (Object item : values) {
                        if (item instanceof AstNode child) visit(file, child, diagnostics, jvmGlobals, allowAsync);
                    }
                }
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect Qin syntax in " + node.type(), error);
            }
        }
    }

    private boolean isJvmGlobalCandidate(String name) {
        return name != null && ("RegExp".equals(name) || "Promise".equals(name) || "globalThis".equals(name)
                || BROWSER_GLOBALS.contains(name));
    }

    private void validateJvmGlobalUse(Path file, String name, AstNode node, List<QinEsmDiagnostic> diagnostics) {
        if ("RegExp".equals(name) && node instanceof NewExpression expression
                && expression.callee() instanceof Identifier callee && name.equals(callee.name())) {
            validateRegExpConstructor(file, expression, diagnostics);
        } else if ("Object".equals(name) && node instanceof CallExpression call) {
            validateDescriptorCall(file, call, diagnostics);
        } else if (node instanceof Identifier identifier && name.equals(identifier.name())) {
            addUnsupportedGlobalDiagnostic(file, identifier, name, diagnostics);
        }
    }

    private void validateGlobalNamespace(Path file, AstNode program, List<QinEsmDiagnostic> diagnostics) {
        Set<Identifier> consumed = Collections.newSetFromMap(new IdentityHashMap<>());
        QinLexicalBindingScanner.forEachUnbound(program, "globalThis", node -> {
            if (node instanceof MemberExpression member && globalThisReference(member.object()) instanceof Identifier receiver) {
                consumed.add(receiver);
                String key = propertyName(member.property(), member.computed());
                if (key == null && member.computed()) {
                    addDiagnostic(file, member.property(), "QIN_JS_UNSUPPORTED_DYNAMIC_GLOBAL_KEY",
                            "Qin JVM globalThis member names must be known at compilation", diagnostics);
                } else {
                    addUnsupportedGlobalDiagnostic(file, member.property(), key, diagnostics);
                }
            } else if (node instanceof UnaryExpression unary && "typeof".equals(unary.operator())
                    && globalThisReference(unary.argument()) instanceof Identifier reference) {
                consumed.add(reference);
            } else if (node instanceof Identifier reference && "globalThis".equals(reference.name())
                    && !consumed.contains(reference)) {
                addDiagnostic(file, reference, "QIN_JS_UNSUPPORTED_GLOBAL_OBJECT_VALUE",
                        "Qin JVM supports statically named globalThis members. Use a typed map or service object for shared state",
                        diagnostics);
            }
        });
    }

    private AstNode globalThisReference(AstNode node) {
        while (node instanceof ParenthesizedExpression parentheses) {
            node = parentheses.expression();
        }
        return node instanceof Identifier identifier && "globalThis".equals(identifier.name()) ? identifier : null;
    }

    private String descriptorMethod(AstNode node) {
        if (!(node instanceof CallExpression call) || !(call.callee() instanceof MemberExpression member)
                || !(member.object() instanceof Identifier receiver) || !"Object".equals(receiver.name())) {
            return null;
        }
        String name = propertyName(member.property(), member.computed());
        return "defineProperty".equals(name) || "defineProperties".equals(name) ? name : null;
    }

    static String propertyName(AstNode key, boolean computed) {
        if (!computed && key instanceof Identifier identifier) return identifier.name();
        if (key instanceof ParenthesizedExpression parenthesized) {
            return propertyName(parenthesized.expression(), true);
        }
        if (key instanceof BinaryExpression binary && "+".equals(binary.operator())) {
            String left = propertyName(binary.left(), true);
            String right = propertyName(binary.right(), true);
            return left != null && right != null ? left + right : null;
        }
        String text = unescapedString(key);
        if (text != null || !(key instanceof Literal literal)
                || !(literal.value() instanceof String) || literal.regex() != null) return text;
        String raw = literal.raw();
        if (raw == null || raw.length() < 2) return null;
        char quote = raw.charAt(0);
        if ((quote != '\'' && quote != '"') || raw.charAt(raw.length() - 1) != quote) return null;
        // Global capability names are identifiers. Resolve escaped identifier characters without
        // interpreting other escape forms as names that might have different runtime values.
        var escapes = IDENTIFIER_KEY_ESCAPE.matcher(raw.substring(1, raw.length() - 1));
        StringBuffer decoded = new StringBuffer();
        while (escapes.find()) {
            String hex = escapes.group(1) != null ? escapes.group(1)
                    : escapes.group(2) != null ? escapes.group(2) : escapes.group(3);
            int codePoint = Integer.parseInt(hex, 16);
            if (!Character.isValidCodePoint(codePoint) || !Character.isJavaIdentifierPart(codePoint)) return null;
            escapes.appendReplacement(decoded, java.util.regex.Matcher.quoteReplacement(Character.toString(codePoint)));
        }
        escapes.appendTail(decoded);
        return decoded.indexOf("\\") < 0 ? decoded.toString() : null;
    }

    private void validateDescriptorCall(Path file, CallExpression call, List<QinEsmDiagnostic> diagnostics) {
        String method = descriptorMethod(call);
        if ("defineProperty".equals(method) && call.arguments().size() >= 3) {
            rejectAttributeOnlyDescriptor(file, call.arguments().get(2), diagnostics);
        } else if ("defineProperties".equals(method) && call.arguments().size() >= 2
                && call.arguments().get(1) instanceof ObjectExpression descriptors) {
            for (AstNode element : descriptors.properties()) {
                if (element instanceof Property property) {
                    rejectAttributeOnlyDescriptor(file, property.value(), diagnostics);
                }
            }
        }
    }

    private void rejectAttributeOnlyDescriptor(Path file, AstNode node, List<QinEsmDiagnostic> diagnostics) {
        if (!(node instanceof ObjectExpression descriptor)) return;
        boolean hasAttributes = false;
        for (AstNode element : descriptor.properties()) {
            if (!(element instanceof Property property)) return;
            String name = propertyName(property.key(), property.computed());
            if (name == null || "value".equals(name) || "get".equals(name) || "set".equals(name)) return;
            if ("writable".equals(name) || "enumerable".equals(name) || "configurable".equals(name)) {
                hasAttributes = true;
            }
        }
        if (hasAttributes) {
            addDiagnostic(file, node, "QIN_JS_UNSUPPORTED_OBJECT_DEFINE_PROPERTY",
                    "Qin JVM does not apply attribute-only descriptors; use a declared field or accessor", diagnostics);
        }
    }

    private void addUnsupportedGlobalDiagnostic(Path file, AstNode node, String name, List<QinEsmDiagnostic> diagnostics) {
        if ("Promise".equals(name)) {
            addDiagnostic(file, node, "QIN_JS_UNSUPPORTED_PROMISE",
                    "Qin JVM source uses synchronous calls; use an explicit Java concurrency API for tasks", diagnostics);
        } else if (name != null && BROWSER_GLOBALS.contains(name)) {
            addDiagnostic(file, node, "QIN_JS_UNSUPPORTED_BROWSER_GLOBAL",
                    name + " is a browser or JavaScript host API; use it in the browser or choose a Java API", diagnostics);
        }
    }

    private void validateRegExpConstructor(Path file, NewExpression expression, List<QinEsmDiagnostic> diagnostics) {
        var arguments = expression.arguments();
        if (arguments.isEmpty() || arguments.size() > 2) {
            return;
        }
        String pattern = unescapedString(arguments.getFirst());
        String flags = arguments.size() == 1 ? "" : unescapedString(arguments.get(1));
        if (pattern == null || flags == null) {
            return;
        }
        try {
            JavaEsmRegExp.validateLiteral(pattern, flags);
        } catch (IllegalArgumentException failure) {
            addDiagnostic(file, expression, "QIN_JS_UNSUPPORTED_REGEXP_CONSTRUCTOR", failure.getMessage(), diagnostics);
        }
    }

    private static String unescapedString(AstNode node) {
        if (!(node instanceof Literal literal) || !(literal.value() instanceof String) || literal.regex() != null) {
            return null;
        }
        String raw = literal.raw();
        if (raw == null || raw.length() < 2 || raw.indexOf('\\') >= 0) {
            return null;
        }
        char quote = raw.charAt(0);
        return (quote == '\'' || quote == '"') && raw.charAt(raw.length() - 1) == quote
                ? raw.substring(1, raw.length() - 1) : null;
    }

    private void validateRegExpLiteral(Path file, Literal literal, List<QinEsmDiagnostic> diagnostics) {
        String raw = literal.raw();
        int closingSlash = raw.lastIndexOf('/');
        try {
            JavaEsmRegExp.validateLiteral(raw.substring(1, closingSlash), raw.substring(closingSlash + 1));
        } catch (IllegalArgumentException failure) {
            addDiagnostic(file, literal, "QIN_JS_UNSUPPORTED_REGEXP_LITERAL", failure.getMessage(), diagnostics);
        }
    }

    private void addDiagnostic(Path file, AstNode node, String code, String message,
            List<QinEsmDiagnostic> diagnostics) {
        int line = node.location() == null ? 1 : node.location().start().line();
        int column = node.location() == null ? 1 : node.location().start().column();
        diagnostics.add(new QinEsmDiagnostic(code, message, file, line, column));
    }
}
