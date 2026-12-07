package com.qin.parser;

import com.subhuti.struct.SubhutiCst;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Line-framed stdio bridge for consumers of the Java Qin editor parser. */
public final class QinParserWorkerMain {
    private QinParserWorkerMain() { }

    public static void main(String[] args) throws Exception {
        var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        var output = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        for (String line; (line = input.readLine()) != null;) {
            var fields = line.split("\t", 3);
            long version = Long.parseLong(fields[0]);
            Map<String, Object> reply = new LinkedHashMap<>();
            reply.put("version", version);
            try {
                if (fields.length != 3) throw new IllegalArgumentException("Missing Qin parser request fields");
                String source = decodeSource(fields[2]);
                switch (fields[1]) {
                    case "editor" -> writeEditorResult(source, reply);
                    case "javaEntities" -> reply.put("javaEntities", QinJavaEntitySymbols.scan(Path.of(source)));
                    case "strict" -> {
                        var parser = new QinParser(QinEditorParser.maskSourcePrefix(source));
                        var root = parser.Program(QinParser.SourceType.MODULE);
                        reply.put("ok", root != null && !parser.isParserFail() && parser.isAtEnd());
                        if (root != null) reply.put("cst", encodeCst(root));
                        reply.put("diagnostics", parser.getDiagnostics().stream().map(item ->
                            Map.of("message", item.message(), "offset", item.offset(), "length", 0)).toList());
                    }
                    default -> throw new IllegalArgumentException("Unknown Qin parser mode");
                }
            } catch (RuntimeException | java.io.IOException failure) {
                reply.clear();
                reply.put("version", version);
                reply.put("error", failure.toString());
            }
            output.println(toJson(reply));
        }
    }

    private static void writeEditorResult(String source, Map<String, Object> reply) {
        var parsed = QinEditorParser.parse(source);
        reply.put("ok", parsed.cst() != null && parsed.diagnostics().isEmpty());
        if (parsed.cst() != null) reply.put("cst", encodeCst(parsed.cst()));
        reply.put("diagnostics", parsed.diagnostics().stream().map(item -> {
            Map<String, Object> diagnostic = new LinkedHashMap<>();
            diagnostic.put("message", item.message());
            diagnostic.put("offset", item.offset());
            diagnostic.put("length", item.length());
            if (item.expected() != null) diagnostic.put("expected", item.expected());
            return diagnostic;
        }).toList());
    }

    private static String toJson(Object value) {
        var sb = new StringBuilder(256);
        appendJson(sb, value);
        return sb.toString();
    }

    private static void appendJson(StringBuilder sb, Object value) {
        if (value == null) { sb.append("null"); return; }
        if (value instanceof Boolean || value instanceof Number) { sb.append(value); return; }
        if (value instanceof String s) {
            sb.append('"');
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '"' -> sb.append("\\\"");
                    case '\\' -> sb.append("\\\\");
                    case '\b' -> sb.append("\\b");
                    case '\f' -> sb.append("\\f");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                        else sb.append(c);
                    }
                }
            }
            sb.append('"');
            return;
        }
        if (value instanceof Map<?, ?> map) {
            sb.append('{');
            boolean first = true;
            for (var e : map.entrySet()) {
                if (!first) sb.append(',');
                first = false;
                appendJson(sb, String.valueOf(e.getKey()));
                sb.append(':');
                appendJson(sb, e.getValue());
            }
            sb.append('}');
            return;
        }
        if (value instanceof Iterable<?> it) {
            sb.append('[');
            boolean first = true;
            for (var item : it) {
                if (!first) sb.append(',');
                first = false;
                appendJson(sb, item);
            }
            sb.append(']');
            return;
        }
        appendJson(sb, String.valueOf(value));
    }

    private static String decodeSource(String entry) {
        byte[] bytes = Base64.getDecoder().decode(entry);
        if ((bytes.length & 1) != 0) throw new IllegalArgumentException("Invalid UTF-16 document length");
        char[] source = new char[bytes.length / 2];
        for (int i = 0; i < source.length; i++) {
            source[i] = (char) (Byte.toUnsignedInt(bytes[2 * i]) | Byte.toUnsignedInt(bytes[2 * i + 1]) << 8);
        }
        return new String(source);
    }

    private static Map<String, Object> encodeCst(SubhutiCst node) {
        var result = new LinkedHashMap<String, Object>();
        result.put("name", node.getName());
        if (node.getValue() != null) result.put("value", node.getValue());
        if (node.getLoc() != null) {
            result.put("start", node.getLoc().start().index());
            result.put("end", node.getLoc().end().index());
        }
        if (node.isVirtual()) result.put("virtual", true);
        if (node.isError()) result.put("error", true);
        if (!node.getChildren().isEmpty()) result.put("children", node.getChildren().stream().map(QinParserWorkerMain::encodeCst).toList());
        return result;
    }
}
