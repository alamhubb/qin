package com.qin.parser;

import com.slime.ast.AstNode;
import com.slime.ast.nodes.misc.Program;
import com.subhuti.struct.SubhutiCst;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class QinGeneratedParserWrapperCstAstProbeMain {
    private static final String SOURCE = """
            import QinParser from "@qin/generated-qin-parser-ts";
            import {
              com_slime_parser_SlimeJavascriptParser$SourceType as SourceType
            } from "@qin/generated-qin-parser-ts";
            import { com_slime_parser_cstToAst_SlimeCstToAstUtils as SlimeCstToAstUtils } from "@qin/generated-qin-parser-ts/SlimeCstToAstUtils";
            import { com_slime_parser_cstToAst_SlimeAstCreateUtils as SlimeAstCreateUtils } from "@qin/generated-qin-parser-ts/SlimeAstCreateUtils";
            import { com_slime_java_ast_JavaCstToAst as JavaCstToAst } from "@qin/generated-qin-parser-ts/JavaCstToAst";
            import { com_subhuti_struct_SubhutiSourceLocation as SubhutiSourceLocation } from "@qin/generated-qin-parser-ts/SubhutiSourceLocation";
            import {
              SlimeCstToAst,
              SlimeCstToAstUtils as SlimeCstToAstBridgeUtils,
              registerSlimeCstToAstUtil
            } from "@qin/generated-qin-parser-ts/SlimeCstToAstBridge";

            const parser = new QinParser("export object Counter { value = 1; next() { return this.value + 1; } }");
            const cst = parser.Program(SourceType.__qin_field_MODULE);
            function collectNames(node, names) {
              if (!node) return names;
              names.push(node.getName());
              const children = node.getChildren();
              for (let i = 0; i < children.size(); i++) collectNames(children.get(i), names);
              return names;
            }
            """;

    private QinGeneratedParserWrapperCstAstProbeMain() {
    }

    public static void main(String[] args) {
        QinParserFacade facade = new QinParserFacade();
        SubhutiCst cst = facade.createProgramCst(SOURCE);
        Program ast = facade.createProgramAst(cst);

        Map<String, Integer> counts = new LinkedHashMap<>();
        collectCounts(cst, counts);
        System.out.println("cstName=" + cst.getName());
        System.out.println("astBodySize=" + ast.body().size());
        System.out.println("topCstChildren=" + childNames(cst, 20));
        SubhutiCst moduleBody = findFirstByName(cst, "ModuleBody");
        System.out.println("moduleBodyChildren=" + childNames(moduleBody, 120));
        for (String name : List.of(
                "ModuleBody",
                "ModuleItem",
                "ImportDeclaration",
                "VariableStatement",
                "LexicalDeclaration",
                "FunctionDeclaration",
                "ExpressionStatement")) {
            System.out.println("cstCount." + name + "=" + counts.getOrDefault(name, 0));
        }
        for (AstNode node : ast.body()) {
            System.out.println("astNode=" + node.getClass().getSimpleName());
        }
    }

    private static void collectCounts(SubhutiCst cst, Map<String, Integer> counts) {
        if (cst == null) {
            return;
        }
        counts.merge(cst.getName(), 1, Integer::sum);
        List<SubhutiCst> children = cst.getChildren();
        if (children == null) {
            return;
        }
        for (SubhutiCst child : children) {
            collectCounts(child, counts);
        }
    }

    private static List<String> childNames(SubhutiCst cst, int limit) {
        List<String> names = new ArrayList<>();
        if (cst == null || cst.getChildren() == null) {
            return names;
        }
        for (SubhutiCst child : cst.getChildren()) {
            if (names.size() >= limit) {
                names.add("...");
                break;
            }
            names.add(child.getName() + (child.getValue() == null ? "" : ":" + child.getValue()));
        }
        return names;
    }

    private static SubhutiCst findFirstByName(SubhutiCst cst, String name) {
        if (cst == null) {
            return null;
        }
        if (name.equals(cst.getName())) {
            return cst;
        }
        List<SubhutiCst> children = cst.getChildren();
        if (children == null) {
            return null;
        }
        for (SubhutiCst child : children) {
            SubhutiCst found = findFirstByName(child, name);
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
