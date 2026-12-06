package com.qin.runtime.core;

import com.slime.parser.SlimeParser;
import com.subhuti.struct.SubhutiCst;
import com.subhuti.struct.SubhutiPosition;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Adapts a Java parser CST to the existing frontend compiler input. */
final class QinFrontendParsedInput {
    private QinFrontendParsedInput() { }

    static Map<String, Object> parse(SlimeParser parser, String dialect) {
        SubhutiCst tree = parser.Program(SlimeParser.SourceType.MODULE);
        if (tree == null || parser.isParserFail() || !parser.isAtEnd()) {
            throw new IllegalArgumentException("Java Chevrotain " + dialect + " parse failed: " + parser.getDiagnostics());
        }
        List<Object> tokens = new ArrayList<>();
        Map<String, Object> cst = encodeCst(tree, tokens);
        return Map.of("source", parser.getSourceCode(), "cst", cst, "tokens", tokens);
    }

    private static Map<String, Object> encodeCst(SubhutiCst tree, List<Object> tokens) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("__qin_field_name", tree.getName());
        node.put("__qin_field_value", tree.getValue());
        List<Object> children = new ArrayList<>();
        if (tree.getChildren() != null) {
            for (SubhutiCst child : tree.getChildren()) children.add(encodeCst(child, tokens));
        }
        node.put("__qin_field_children", children);
        var location = tree.getLoc();
        if (location != null) {
            Map<String, Object> loc = new LinkedHashMap<>();
            loc.put("start", encodePosition(location.getStart()));
            loc.put("end", encodePosition(location.getEnd()));
            loc.put("value", tree.getValue());
            loc.put("type", tree.getName());
            loc.put("newLine", location.getNewLine());
            node.put("__qin_field_loc", loc);
            if (tree.getValue() != null && !"EOF".equals(tree.getName())) {
                var start = location.getStart();
                var end = location.getEnd();
                Map<String, Object> token = new LinkedHashMap<>();
                token.put("tokenName", tree.getName());
                token.put("tokenValue", tree.getValue());
                token.put("rowNum", start.getLine());
                token.put("columnStartNum", start.getColumn());
                token.put("columnEndNum", end.getColumn());
                token.put("index", start.getIndex());
                token.put("hasLineBreakBefore", Boolean.TRUE.equals(location.getNewLine()));
                tokens.add(token);
            }
        }
        return node;
    }

    private static Map<String, Integer> encodePosition(SubhutiPosition position) {
        return Map.of("line", position.getLine(), "column", position.getColumn(), "index", position.getIndex());
    }

}
