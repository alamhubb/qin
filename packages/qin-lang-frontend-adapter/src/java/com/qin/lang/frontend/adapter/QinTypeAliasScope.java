package com.qin.lang.frontend.adapter;

import com.qin.parser.QinParserFacade;
import com.slime.ast.AstNode;
import com.slime.ast.nodes.modules.ExportNamedDeclaration;
import com.slime.ast.nodes.typescript.TSTypeAliasDeclaration;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record QinTypeAliasScope(Map<String, TSTypeAliasDeclaration> definitions,
        Map<String, Binding> imports, Map<String, String> nominalTypes) {
    public QinTypeAliasScope {
        definitions = Map.copyOf(definitions);
        imports = Map.copyOf(imports);
        nominalTypes = Map.copyOf(nominalTypes);
    }

    public static QinTypeAliasScope parse(String source,
            Map<String, Binding> imports, Map<String, String> nominalTypes) {
        Map<String, TSTypeAliasDeclaration> definitions = source.isBlank() ? Map.of()
                : collect(new QinParserFacade().parseSource(source).requireProgram().body());
        return new QinTypeAliasScope(definitions, imports, nominalTypes);
    }

    static Map<String, TSTypeAliasDeclaration> collect(List<AstNode> body) {
        Map<String, TSTypeAliasDeclaration> definitions = new LinkedHashMap<>();
        for (AstNode statement : body) {
            AstNode declaration = statement instanceof ExportNamedDeclaration exported ? exported.declaration() : statement;
            if (declaration instanceof TSTypeAliasDeclaration alias
                    && definitions.putIfAbsent(alias.id().name(), alias) != null) {
                throw new IllegalArgumentException("QJS2032 Duplicate type alias " + alias.id().name());
            }
        }
        return definitions;
    }

    public record Binding(Path owner, String name) {}
}
