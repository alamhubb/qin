package com.qin.parser;

import com.slime.codegen.java.JavaCstMatchEmitter;
import com.slime.codegen.java.JavaStaticParserEmitter;
import com.slime.codegen.ts.TypeScriptStaticParserEmitter;
import com.slime.editor.export.EditorArtifactExporter;
import com.slime.runtime.CollectedGrammar;
import com.slime.runtime.Grammar;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Generates Qin's new-architecture artifacts from a single GrammarIr (slime-runtime):
 *  1. Zero-cold-start static Java 25 & TypeScript SubhutiJsonStaticParser + typed CstMatch
 *  2. Auto-derived TextMate, Monarch, VS Code language-configuration, tree-sitter, and --decisions
 *     reports for .qin, .cssts, and .ovs dialects.
 */
public final class QinStaticArchitectureGeneratorMain {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            throw new IllegalArgumentException(
                    "Usage: QinStaticArchitectureGeneratorMain <jsonOutDir> <editorOutDir> [--target=java|ts|all]");
        }
        Path jsonOutDir = Path.of(args[0]);
        Path editorOutDir = Path.of(args[1]);
        String target = "java"; // Default Plan A: Java 25 single kernel (Rolldown-style)
        for (int i = 2; i < args.length; i++) {
            if (args[i].startsWith("--target=")) {
                target = args[i].substring("--target=".length()).trim().toLowerCase();
            }
        }
        if (!target.equals("java") && !target.equals("ts") && !target.equals("all")) {
            throw new IllegalArgumentException("Unsupported --target=" + target + " (expected java, ts, or all)");
        }
        boolean emitJava = target.equals("java") || target.equals("all");
        boolean emitTs = target.equals("ts") || target.equals("all");

        Files.createDirectories(jsonOutDir);
        Files.createDirectories(editorOutDir);

        // 1. SubhutiJson static parser (Java 25 default, TS opt-in via --target=ts|all)
        CollectedGrammar jsonGrammar = collectJsonGrammar();
        if (emitJava) {
            String jsonJava = JavaStaticParserEmitter.emit(
                    jsonGrammar, new JavaStaticParserEmitter.EmitOptions("com.qin.subhutijson", "SubhutiJsonStaticParser"));
            String jsonMatch = JavaCstMatchEmitter.emit(
                    jsonGrammar, "com.qin.subhutijson", "SubhutiJsonStaticParser", "SubhutiJsonMatch");
            Path jsonPkgDir = jsonOutDir.resolve("com/qin/subhutijson");
            Files.createDirectories(jsonPkgDir);
            Files.writeString(jsonPkgDir.resolve("SubhutiJsonStaticParser.java"), jsonJava, StandardCharsets.UTF_8);
            Files.writeString(jsonPkgDir.resolve("SubhutiJsonMatch.java"), jsonMatch, StandardCharsets.UTF_8);
        }
        if (emitTs) {
            String jsonTs = TypeScriptStaticParserEmitter.emit(jsonGrammar, "SubhutiJsonStaticParser");
            Files.writeString(jsonOutDir.resolve("SubhutiJsonStaticParser.ts"), jsonTs, StandardCharsets.UTF_8);
        }
        Files.writeString(jsonOutDir.resolve("subhuti-json.decisions.md"),
                jsonGrammar.decisionReport().toMarkdown("SubhutiJson"), StandardCharsets.UTF_8);

        // 2. Qin / CSSTS / OVS dialect editor artifacts (TextMate, Monarch, language-config, tree-sitter, decisions)
        exportDialect(collectQinDialectGrammar(false, false), "Qin", "qin", editorOutDir);
        exportDialect(collectQinDialectGrammar(true, false), "CssTs", "cssts", editorOutDir);
        exportDialect(collectQinDialectGrammar(true, true), "Ovs", "ovs", editorOutDir);

        System.out.println("QIN_NEW_ARCH_GENERATE_OK target=" + target
                + " jsonOut=" + jsonOutDir + " editorOut=" + editorOutDir);
    }

    private static void exportDialect(CollectedGrammar collected, String name, String ext, Path outDir) throws Exception {
        var art = EditorArtifactExporter.exportAll(collected, name, ext);
        Files.writeString(outDir.resolve(ext + ".tmLanguage.json"), art.textMateJson(), StandardCharsets.UTF_8);
        Files.writeString(outDir.resolve(ext + ".monarch.json"), art.monarchJson(), StandardCharsets.UTF_8);
        Files.writeString(outDir.resolve(ext + ".language-configuration.json"), art.languageConfigJson(), StandardCharsets.UTF_8);
        Files.writeString(outDir.resolve(ext + ".decisions.md"), collected.decisionReport().toMarkdown(name), StandardCharsets.UTF_8);
        Path tsDir = outDir.resolve("tree-sitter").resolve(ext);
        Files.createDirectories(tsDir.resolve("queries"));
        Files.writeString(tsDir.resolve("grammar.js"), art.treeSitterGrammarJs(), StandardCharsets.UTF_8);
        Files.writeString(tsDir.resolve("queries/highlights.scm"), art.treeSitterHighlightsScm(), StandardCharsets.UTF_8);
    }

    public static CollectedGrammar collectJsonGrammar() {
        Grammar g = new Grammar(Grammar.DecisionSemantics.PEG_ORDERED);
        var lbrace = g.literal("LBrace", "{");
        var rbrace = g.literal("RBrace", "}");
        var lbracket = g.literal("LBracket", "[");
        var rbracket = g.literal("RBracket", "]");
        var colon = g.literal("Colon", ":");
        var comma = g.literal("Comma", ",");
        var trueKw = g.literal("True", "true");
        var falseKw = g.literal("False", "false");
        var nullKw = g.literal("Null", "null");
        var str = g.token("StringLiteral", "\"(?:\\\\.|[^\"\\\\\\r\\n])*\"", false);
        var num = g.token("NumericLiteral", "-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?", false);
        g.token("Space", "[ \\t\\r\\n]+", true);

        var doc = g.rule("JsonDocument");
        var val = g.rule("JsonValue");
        var obj = g.rule("JsonObject");
        var member = g.rule("JsonMember");
        var arr = g.rule("JsonArray");

        g.define(doc, () -> { g.subrule(val); g.consume(Grammar.EOF); });
        g.define(val, () -> g.or(
                () -> g.subrule(obj),
                () -> g.subrule(arr),
                () -> g.consume(str),
                () -> g.consume(num),
                () -> g.consume(trueKw),
                () -> g.consume(falseKw),
                () -> g.consume(nullKw)
        ));
        g.define(obj, () -> {
            g.consume(lbrace);
            g.option(() -> {
                g.subrule(member);
                g.many(() -> { g.consume(comma); g.subrule(member); });
            });
            g.consume(rbrace);
        });
        g.define(member, () -> {
            g.consume(str);
            g.consume(colon);
            g.subrule(val);
        });
        g.define(arr, () -> {
            g.consume(lbracket);
            g.option(() -> {
                g.subrule(val);
                g.many(() -> { g.consume(comma); g.subrule(val); });
            });
            g.consume(rbracket);
        });
        g.declareShape(member, "JsonMemberAst", "key", "colon", "value");
        return g.collect(doc);
    }

    public static CollectedGrammar collectQinDialectGrammar(boolean withCssts, boolean withOvs) {
        Grammar g = new Grammar(Grammar.DecisionSemantics.PEG_ORDERED);
        // Core Qin / ESM keywords
        var importKw = g.literal("Import", "import");
        var exportKw = g.literal("Export", "export");
        var fromKw = g.literal("From", "from");
        var asKw = g.literal("As", "as");
        var objectKw = g.literal("Object", "object");
        var classKw = g.literal("Class", "class");
        var interfaceKw = g.literal("Interface", "interface");
        var typeKw = g.literal("Type", "type");
        var constKw = g.literal("Const", "const");
        var letKw = g.literal("Let", "let");
        var funcKw = g.literal("Function", "function");
        var asyncKw = g.literal("Async", "async");
        var awaitKw = g.literal("Await", "await");
        var returnKw = g.literal("Return", "return");
        var ifKw = g.literal("If", "if");
        var elseKw = g.literal("Else", "else");
        var forKw = g.literal("For", "for");
        var whileKw = g.literal("While", "while");
        var trueKw = g.literal("True", "true");
        var falseKw = g.literal("False", "false");
        var nullKw = g.literal("Null", "null");
        var cssKw = withCssts ? g.literal("Css", "css") : null;
        var renderKw = withOvs ? g.literal("Render", "render") : null;

        // Punctuation & operators
        var lbrace = g.literal("LBrace", "{");
        var rbrace = g.literal("RBrace", "}");
        var lparen = g.literal("LParen", "(");
        var rparen = g.literal("RParen", ")");
        var lbracket = g.literal("LBracket", "[");
        var rbracket = g.literal("RBracket", "]");
        var semi = g.literal("Semicolon", ";");
        var colon = g.literal("Colon", ":");
        var comma = g.literal("Comma", ",");
        var dot = g.literal("Dot", ".");
        var assign = g.literal("Assign", "=");
        var eqEq = g.literal("EqEq", "==");
        var nullish = g.literal("Nullish", "??");
        var plus = g.literal("Plus", "+");
        var minus = g.literal("Minus", "-");
        var star = g.literal("Star", "*");
        var slash = g.literal("Slash", "/");

        var ident = g.token("Ident", "[A-Za-z_$][A-Za-z0-9_$]*", false);
        var number = g.token("Number", "[0-9]+(?:\\.[0-9]+)?", false);
        g.token("LineComment", "//[^\\r\\n]*", true);
        g.token("Space", "[ \\t\\r\\n]+", true);

        var program = g.rule("Program");
        var expr = g.rule("Expr");
        var atom = g.rule("Atom");
        g.define(program, () -> { g.many(() -> g.subrule(expr)); g.consume(Grammar.EOF); });
        g.defineExpression(expr, () -> g.subrule(atom),
                new Grammar.BinaryOperator(nullish, 1, Grammar.Associativity.LEFT),
                new Grammar.BinaryOperator(eqEq, 2, Grammar.Associativity.LEFT),
                new Grammar.BinaryOperator(plus, 3, Grammar.Associativity.LEFT),
                new Grammar.BinaryOperator(minus, 3, Grammar.Associativity.LEFT),
                new Grammar.BinaryOperator(star, 4, Grammar.Associativity.LEFT),
                new Grammar.BinaryOperator(slash, 4, Grammar.Associativity.LEFT)
        );
        g.define(atom, () -> g.or(
                () -> g.consume(ident),
                () -> g.consume(number),
                () -> g.consume(trueKw),
                () -> g.consume(falseKw),
                () -> g.consume(nullKw)
        ));

        if (withCssts && cssKw != null) {
            g.declareRegion("csstsBlock", cssKw, rbrace, "source.css", false, "meta.embedded.cssts");
        }
        if (withOvs && renderKw != null) {
            g.declareRegion("ovsRenderBlock", renderKw, rbrace, "source.ovs", false, "meta.embedded.ovs");
        }
        // Keep references live for grammar vocabulary completeness
        if (importKw == null || exportKw == null || fromKw == null || asKw == null || objectKw == null
                || classKw == null || interfaceKw == null || typeKw == null || constKw == null || letKw == null
                || funcKw == null || asyncKw == null || awaitKw == null || returnKw == null || ifKw == null
                || elseKw == null || forKw == null || whileKw == null || lbrace == null || lparen == null
                || rparen == null || lbracket == null || rbracket == null || semi == null || colon == null
                || comma == null || dot == null || assign == null) {
            throw new IllegalStateException();
        }
        return g.collect(program);
    }
}
