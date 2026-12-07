package com.qin.subhutijson;

import java.util.*;

/**
 * Auto-generated typed CST destructurer & Shape AST mapper for SubhutiJsonStaticParser.
 * Zero external dependencies.
 */
public final class SubhutiJsonMatch {
    private SubhutiJsonMatch() { }

    public record JsonDocumentView(int node, int start, int end, List<Integer> children) { }
    public static Optional<JsonDocumentView> matchJsonDocument(SubhutiJsonStaticParser p, int nodeIdx) {
        if (nodeIdx < 0 || p.nodeKind(nodeIdx) != 1 || !"JsonDocument".equals(p.ruleName(nodeIdx))) return Optional.empty();
        List<Integer> kids = new ArrayList<>();
        for (int c = p.firstChild(nodeIdx); c >= 0; c = p.nextSibling(c)) kids.add(c);
        return Optional.of(new JsonDocumentView(nodeIdx, p.nodeStart(nodeIdx), p.nodeEnd(nodeIdx), List.copyOf(kids)));
    }

    public record JsonValueView(int node, int start, int end, List<Integer> children) { }
    public static Optional<JsonValueView> matchJsonValue(SubhutiJsonStaticParser p, int nodeIdx) {
        if (nodeIdx < 0 || p.nodeKind(nodeIdx) != 1 || !"JsonValue".equals(p.ruleName(nodeIdx))) return Optional.empty();
        List<Integer> kids = new ArrayList<>();
        for (int c = p.firstChild(nodeIdx); c >= 0; c = p.nextSibling(c)) kids.add(c);
        return Optional.of(new JsonValueView(nodeIdx, p.nodeStart(nodeIdx), p.nodeEnd(nodeIdx), List.copyOf(kids)));
    }

    public record JsonObjectView(int node, int start, int end, List<Integer> children) { }
    public static Optional<JsonObjectView> matchJsonObject(SubhutiJsonStaticParser p, int nodeIdx) {
        if (nodeIdx < 0 || p.nodeKind(nodeIdx) != 1 || !"JsonObject".equals(p.ruleName(nodeIdx))) return Optional.empty();
        List<Integer> kids = new ArrayList<>();
        for (int c = p.firstChild(nodeIdx); c >= 0; c = p.nextSibling(c)) kids.add(c);
        return Optional.of(new JsonObjectView(nodeIdx, p.nodeStart(nodeIdx), p.nodeEnd(nodeIdx), List.copyOf(kids)));
    }

    public record JsonMemberAst(int node, int start, int end, List<Integer> children, String key, String colon, String value) { }
    public static Optional<JsonMemberAst> matchJsonMember(SubhutiJsonStaticParser p, int nodeIdx) {
        if (nodeIdx < 0 || p.nodeKind(nodeIdx) != 1 || !"JsonMember".equals(p.ruleName(nodeIdx))) return Optional.empty();
        List<Integer> kids = new ArrayList<>();
        for (int c = p.firstChild(nodeIdx); c >= 0; c = p.nextSibling(c)) kids.add(c);
        String f_0 = kids.size() > 0 ? p.nodeText(kids.get(0)) : "";
        String f_1 = kids.size() > 1 ? p.nodeText(kids.get(1)) : "";
        String f_2 = kids.size() > 2 ? p.nodeText(kids.get(2)) : "";
        return Optional.of(new JsonMemberAst(nodeIdx, p.nodeStart(nodeIdx), p.nodeEnd(nodeIdx), List.copyOf(kids), f_0, f_1, f_2));
    }

    public record JsonArrayView(int node, int start, int end, List<Integer> children) { }
    public static Optional<JsonArrayView> matchJsonArray(SubhutiJsonStaticParser p, int nodeIdx) {
        if (nodeIdx < 0 || p.nodeKind(nodeIdx) != 1 || !"JsonArray".equals(p.ruleName(nodeIdx))) return Optional.empty();
        List<Integer> kids = new ArrayList<>();
        for (int c = p.firstChild(nodeIdx); c >= 0; c = p.nextSibling(c)) kids.add(c);
        return Optional.of(new JsonArrayView(nodeIdx, p.nodeStart(nodeIdx), p.nodeEnd(nodeIdx), List.copyOf(kids)));
    }

}
