package com.qin.parser;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Zero-dependency Java 25 stdio JSON-RPC 2.0 Content Mapper server for TypeScript 7.1 (tsgo) contentMappers.
 * Replaces the Node.js + Volar bridge by serving .qin -> virtual .ts + bidirectional source mappings directly.
 *
 * Protocol (line-delimited JSON-RPC 2.0 over stdin/stdout):
 *   Request : {"jsonrpc":"2.0","id":1,"method":"mapContent","params":{"uri":"file:///A.qin","text":"..."}}
 *   Response: {"jsonrpc":"2.0","id":1,"result":{"virtualText":"...","extension":".ts","mappings":[...]}}
 */
public final class QinContentMapperMain {

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String response = handleRequest(line);
            if (response != null) {
                writer.println(response);
            }
        }
    }

    public static String handleRequest(String jsonLine) {
        String id = extractRawField(jsonLine, "id");
        String method = extractStringField(jsonLine, "method");
        if ("shutdown".equals(method) || "exit".equals(method)) {
            return "{\"jsonrpc\":\"2.0\",\"id\":" + (id != null ? id : "null") + ",\"result\":null}";
        }
        if (!"mapContent".equals(method)) {
            return "{\"jsonrpc\":\"2.0\",\"id\":" + (id != null ? id : "null")
                    + ",\"error\":{\"code\":-32601,\"message\":\"Method not found: " + escJson(String.valueOf(method)) + "\"}}";
        }
        String text = extractStringField(jsonLine, "text");
        if (text == null) text = "";
        QinVirtualTsMapper.MappedContent mapped = QinVirtualTsMapper.map(text);
        return buildResultJson(id != null ? id : "null", mapped);
    }

    private static String buildResultJson(String id, QinVirtualTsMapper.MappedContent mapped) {
        StringBuilder sb = new StringBuilder(mapped.virtualText().length() + 256);
        sb.append("{\"jsonrpc\":\"2.0\",\"id\":").append(id).append(",\"result\":{");
        sb.append("\"virtualText\":\"").append(escJson(mapped.virtualText())).append("\",");
        sb.append("\"extension\":\"").append(escJson(mapped.extension())).append("\",");
        sb.append("\"mappings\":[");
        List<QinVirtualTsMapper.SourceMapping> list = mapped.mappings();
        for (int i = 0; i < list.size(); i++) {
            var m = list.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"sourceStart\":").append(m.sourceStart())
              .append(",\"sourceEnd\":").append(m.sourceEnd())
              .append(",\"generatedStart\":").append(m.generatedStart())
              .append(",\"generatedEnd\":").append(m.generatedEnd()).append('}');
        }
        sb.append("]}}");
        return sb.toString();
    }

    private static String extractRawField(String json, String key) {
        String needle = "\"" + key + "\"";
        int idx = json.indexOf(needle);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx + needle.length());
        if (colon < 0) return null;
        int p = colon + 1;
        while (p < json.length() && Character.isWhitespace(json.charAt(p))) p++;
        if (p >= json.length()) return null;
        if (json.charAt(p) == '"') {
            String s = readJsonString(json, p);
            return s == null ? null : "\"" + escJson(s) + "\"";
        }
        int end = p;
        while (end < json.length() && ",}] \t\r\n".indexOf(json.charAt(end)) < 0) end++;
        return json.substring(p, end);
    }

    private static String extractStringField(String json, String key) {
        String needle = "\"" + key + "\"";
        int idx = json.indexOf(needle);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx + needle.length());
        if (colon < 0) return null;
        int p = colon + 1;
        while (p < json.length() && Character.isWhitespace(json.charAt(p))) p++;
        if (p >= json.length() || json.charAt(p) != '"') return null;
        return readJsonString(json, p);
    }

    private static String readJsonString(String json, int quoteStart) {
        StringBuilder sb = new StringBuilder();
        for (int i = quoteStart + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char n = json.charAt(++i);
                switch (n) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (i + 4 < json.length()) {
                            sb.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                            i += 4;
                        }
                    }
                    default -> sb.append(n);
                }
            } else if (c == '"') {
                return sb.toString();
            } else {
                sb.append(c);
            }
        }
        return null;
    }

    private static String escJson(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
