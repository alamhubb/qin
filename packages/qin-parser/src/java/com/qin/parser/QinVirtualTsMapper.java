package com.qin.parser;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java 25 lowering of .qin source files to Virtual TypeScript + exact UTF-16 source mappings.
 * Designed as the core engine behind QinContentMapperMain for TypeScript 7.1 (tsgo) contentMappers,
 * eliminating the Node.js + Volar wrapper layer.
 */
public final class QinVirtualTsMapper {

    public record SourceMapping(int sourceStart, int sourceEnd, int generatedStart, int generatedEnd) { }

    public record MappedContent(String virtualText, String extension, List<SourceMapping> mappings) {
        public MappedContent { mappings = List.copyOf(mappings); }
    }

    private static final Pattern JAVA_IMPORT = Pattern.compile(
            "(?m)^([ \\t]*)(import\\s+\\{([^}]+)\\}\\s+from\\s+[\"']java:([^\"']+)[\"']\\s*;?)");
    private static final Pattern OBJECT_DECL = Pattern.compile(
            "(?m)^([ \\t]*)(export\\s+)?object\\s+([A-Za-z_$][A-Za-z0-9_$]*)\\s*\\{");

    private QinVirtualTsMapper() { }

    public static MappedContent map(String source) {
        Objects.requireNonNull(source, "source");
        StringBuilder out = new StringBuilder(source.length() + 128);
        List<SourceMapping> mappings = new ArrayList<>();
        List<String> objectExports = new ArrayList<>();

        // Collect all non-overlapping rewrite spans sorted by start offset
        record Span(int start, int end, String kind, String indent, String extra1, String extra2) { }
        List<Span> spans = new ArrayList<>();

        Matcher jm = JAVA_IMPORT.matcher(source);
        while (jm.find()) {
            spans.add(new Span(jm.start(), jm.end(), "JAVA_IMPORT", jm.group(1), jm.group(3), jm.group(4)));
        }
        Matcher om = OBJECT_DECL.matcher(source);
        while (om.find()) {
            spans.add(new Span(om.start(), om.end(), "OBJECT_DECL", om.group(1), om.group(2) != null ? "export" : "", om.group(3)));
        }
        spans.sort(Comparator.comparingInt(Span::start));

        int cursor = 0;
        for (Span s : spans) {
            if (s.start() < cursor) continue;
            if (s.start() > cursor) {
                appendMapped(out, mappings, source, cursor, s.start());
            }
            if ("JAVA_IMPORT".equals(s.kind())) {
                // Lower `import { Greeter as G } from "java:demo"` -> `declare const G: any; /* java:demo */`
                out.append(s.indent());
                String[] parts = s.extra1().split(",");
                for (int i = 0; i < parts.length; i++) {
                    String part = parts[i].trim();
                    if (part.isEmpty()) continue;
                    String localName = part.contains(" as ")
                            ? part.substring(part.indexOf(" as ") + 4).trim()
                            : part;
                    int localSrcPos = source.indexOf(localName, s.start());
                    out.append("declare const ");
                    int genNameStart = out.length();
                    out.append(localName);
                    if (localSrcPos >= s.start() && localSrcPos + localName.length() <= s.end()) {
                        mappings.add(new SourceMapping(localSrcPos, localSrcPos + localName.length(),
                                genNameStart, out.length()));
                    }
                    out.append(": any;");
                    if (i + 1 < parts.length) out.append(' ');
                }
                out.append(" /* java:").append(s.extra2()).append(" */");
            } else if ("OBJECT_DECL".equals(s.kind())) {
                // Lower `[export] object Counter {` -> `class __QinObject_Counter {` + deferred `const Counter`
                String objName = s.extra2();
                boolean exported = !s.extra1().isEmpty();
                out.append(s.indent()).append("class __QinObject_");
                int nameSrcPos = source.indexOf(objName, s.start());
                int genNameStart = out.length();
                out.append(objName);
                if (nameSrcPos >= s.start() && nameSrcPos + objName.length() <= s.end()) {
                    mappings.add(new SourceMapping(nameSrcPos, nameSrcPos + objName.length(),
                            genNameStart, out.length()));
                }
                out.append(" {");
                objectExports.add((exported ? "export " : "") + "const " + objName + " = new __QinObject_" + objName + "();");
            }
            cursor = s.end();
        }
        if (cursor < source.length()) {
            appendMapped(out, mappings, source, cursor, source.length());
        }
        if (!objectExports.isEmpty()) {
            out.append("\n// Qin singleton object bindings\n");
            for (String binding : objectExports) {
                out.append(binding).append('\n');
            }
        }
        return new MappedContent(out.toString(), ".ts", mappings);
    }

    private static void appendMapped(StringBuilder out, List<SourceMapping> mappings,
                                     String source, int start, int end) {
        int genStart = out.length();
        out.append(source, start, end);
        mappings.add(new SourceMapping(start, end, genStart, out.length()));
    }
}
