package com.qin.parser;

import com.slime.chevrotain.FlatCstArena;
import com.slime.chevrotain.validation.ArenaValidationSupport;
import com.subhuti.chevrotain.direct.chevrotain.parse.ExceptionsPublic.RecognitionException;
import com.subhuti.chevrotain.direct.types.IToken;
import com.subhuti.lexer.SubhutiLexer.LexerException;
import com.subhuti.struct.SubhutiCst;

import java.util.List;
import java.util.Objects;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;

/** Parses the current editor document with the generated Qin grammar and recovery enabled. */
public final class QinEditorParser {
    private QinEditorParser() { }

    public record Diagnostic(String message, int offset, int length, String expected) { }

    public record Result(SubhutiCst cst, List<Diagnostic> diagnostics) {
        public Result { diagnostics = List.copyOf(diagnostics); }
    }

    /** High-throughput LSP/IDE entry returning a compact {@link FlatCstArena} with recovery diagnostics. */
    public static FlatCstArena parseArena(String source) {
        Objects.requireNonNull(source, "source");
        String masked = maskSourcePrefix(source);
        var stream = QinParser.lexEditorFlat(masked);
        var parsed = QinParser.parseEditorCst(stream);
        var diags = new ArrayList<FlatCstArena.Diagnostic>();
        for (var error : parsed.diagnostics()) {
            var d = syntaxDiagnostic((RecognitionException) error, source.length());
            diags.add(new FlatCstArena.Diagnostic("SYNTAX", d.message(), d.offset(), d.length(), d.expected()));
        }
        var arena = FlatCstArena.fromSubhutiCst(parsed.cst(), stream, diags);
        var allDiags = ArenaValidationSupport.collectEditorDiagnostics(arena);
        allDiags.sort(Comparator.comparingInt(FlatCstArena.Diagnostic::offset));
        return arena.withDiagnostics(allDiags);
    }

    public static Result parse(String source) {
        Objects.requireNonNull(source, "source");
        try {
            var parsed = QinParser.parseEditorCst(maskSourcePrefix(source));
            var diagnostics = new ArrayList<Diagnostic>();
            for (var error : parsed.diagnostics()) {
                diagnostics.add(syntaxDiagnostic((RecognitionException) error, source.length()));
            }
            collectIncompleteMembers(parsed.cst(), diagnostics);
            diagnostics.sort(Comparator.comparingInt(Diagnostic::offset));
            return new Result(parsed.cst(), diagnostics);
        } catch (RecognitionException error) {
            return new Result(null, List.of(syntaxDiagnostic(error, source.length())));
        } catch (LexerException error) {
            if (error.getKind() != LexerException.Kind.INVALID_INPUT) throw error;
            int start = Math.min(error.getIndex(), source.length());
            int end = error.getEndIndex() >= start ? error.getEndIndex() : start + 1;
            return new Result(null, List.of(new Diagnostic(error.getMessage(), start,
                    Math.min(end, source.length()) - start, null)));
        }
    }

    private static Diagnostic syntaxDiagnostic(RecognitionException error, int sourceLength) {
        String expected = error.data.get("expectedText") instanceof String text ? text : null;
        String message = error.getMessage();
        if (message != null && message.startsWith("Expecting: one of these possible Token sequences:")) {
            message = "Unexpected " + (error.data.get("token") instanceof IToken token && !token.image().isEmpty()
                    ? "token '" + token.image() + "'" : "end of input");
        }
        if (error.data.get("token") instanceof IToken token && token.get("startOffset") instanceof Number offset
                && offset.intValue() >= 0 && offset.intValue() < sourceLength) {
            int start = offset.intValue();
            return new Diagnostic(message, start, Math.min(token.image().length(), sourceLength - start), expected);
        }
        return new Diagnostic(message, sourceLength, 0, expected);
    }

    private static void collectIncompleteMembers(SubhutiCst root, List<Diagnostic> diagnostics) {
        var pending = new ArrayDeque<SubhutiCst>();
        pending.push(root);
        while (!pending.isEmpty()) {
            var node = pending.pop();
            if (node.getName().equals("IncompleteMemberAccessProperty")) {
                diagnostics.add(new Diagnostic("Expected a member name after '.'", node.getLoc().end().index(), 0, null));
            }
            pending.addAll(node.getChildren());
        }
    }

    // Whitespace keeps parser offsets in the exact UTF-16 coordinate space of the open document.
    static String maskSourcePrefix(String source) {
        int start = source.startsWith("\uFEFF") ? 1 : 0;
        int end = start;
        if (source.startsWith("#!", start)) {
            end += 2;
            while (end < source.length() && "\r\n\u2028\u2029".indexOf(source.charAt(end)) < 0) end++;
        }
        return end == 0 ? source : " ".repeat(end) + source.substring(end);
    }
}
