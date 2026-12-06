package com.qin.parser;

import com.subhuti.struct.SubhutiCst;

import java.util.ArrayDeque;

public final class QinEditorParserSmokeTestMain {
    public static void main(String[] args) {
        String valid = "\uFEFF#!/usr/bin/env qin\r\n  const label = '中文😀';\r\nconst next = User.id;";
        var parsed = QinEditorParser.parse(valid);
        var strict = new QinParserFacade().parseSource(valid).cst();
        require(parsed.diagnostics().isEmpty() && parsed.cst().toTreeString().equals(strict.toTreeString()),
                "Editor and compiler CSTs differ on valid Qin");
        require(token(parsed.cst(), "next").getLoc().getStart().getIndex() == valid.indexOf("next"),
                "The editor token position must include BOM, hashbang, CRLF and UTF-16 characters");

        String member = "User.";
        var missingMember = QinEditorParser.parse(member);
        require(missingMember.cst() != null && token(missingMember.cst(), "User") != null
                && token(missingMember.cst(), ".") != null, "Missing member must preserve User.: " + missingMember);
        require(missingMember.diagnostics().stream().anyMatch(item -> item.offset() == member.length()),
                "Missing member must be diagnosed at the cursor: " + missingMember.diagnostics());
        String memberBeforeDeclaration = "User.\r\nconst next = 2;";
        var following = QinEditorParser.parse(memberBeforeDeclaration);
        require(token(following.cst(), "const") != null && !token(following.cst(), "const").isError()
                && token(following.cst(), "next") != null, "Incomplete member must preserve the next statement");
        for (String multiline : new String[] { "User.\r\nconst;", "User.\nconst[0];", "User.\nconst\nother();", "User.\nconst as string;" }) {
            var editor = QinEditorParser.parse(multiline);
            require(editor.diagnostics().isEmpty() && editor.cst().toTreeString().equals(
                    new QinParserFacade().createProgramCst(multiline).toTreeString()),
                    "Editor recovery changed valid multiline member access: " + multiline);
        }

        String missingParen = "const value = db.select(User.id;\r\nconst next = 2;";
        var recovered = QinEditorParser.parse(missingParen);
        require(recovered.cst() != null && token(recovered.cst(), "next") != null,
                "Missing ')' swallowed the following declaration: " + recovered);
        require(!recovered.diagnostics().isEmpty(), "Missing ')' must be diagnosed");
        require(token(recovered.cst(), "next").getLoc().start().index() == missingParen.indexOf("next"),
                "Recovery must retain the following declaration's exact range");
        for (String invalid : new String[] { member, "User.id().", missingParen }) {
            var parser = new QinParser(invalid);
            require(parser.Program(QinParser.SourceType.MODULE) == null && parser.isParserFail(),
                    "Strict compilation accepted editor-only input " + invalid);
        }
        require(QinEditorParser.parse("const next = 2;").diagnostics().isEmpty(),
                "An editor parse must clear diagnostics from the previous document");
        System.out.println("QIN_EDITOR_PARSER_OK");
    }

    private static SubhutiCst token(SubhutiCst root, String value) {
        var pending = new ArrayDeque<SubhutiCst>();
        pending.push(root);
        while (!pending.isEmpty()) {
            var node = pending.pop();
            if (value.equals(node.getValue())) return node;
            pending.addAll(node.getChildren());
        }
        return null;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
