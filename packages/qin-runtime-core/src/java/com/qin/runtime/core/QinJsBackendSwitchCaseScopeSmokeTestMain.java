package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrBreakStatement;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrSwitchCase;
import com.qin.lang.ir.QinIrSwitchStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinJsBackendSwitchCaseScopeSmokeTestMain {
    private QinJsBackendSwitchCaseScopeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrClassDeclaration(
                        "demo",
                        "SwitchScopeBox",
                        null,
                        List.of(),
                        List.of(),
                        List.of(new QinIrMethodDeclaration(
                                "read",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter("kind", QinIrTypeRef.stringType(), List.of())),
                                List.of(),
                                null,
                                List.of(new QinIrSwitchStatement(
                                        new QinIrIdentifierReference("kind"),
                                        List.of(
                                                new QinIrSwitchCase(
                                                        new QinIrStringLiteral("a"),
                                                        List.of(
                                                                new QinIrLocalDeclarationStatement("value", new QinIrStringLiteral("a")),
                                                                new QinIrReturnStatement(new QinIrIdentifierReference("value")))),
                                                new QinIrSwitchCase(
                                                        new QinIrStringLiteral("b"),
                                                        List.of(
                                                                new QinIrLocalDeclarationStatement("value", new QinIrStringLiteral("b")),
                                                                new QinIrReturnStatement(new QinIrIdentifierReference("value")))),
                                                new QinIrSwitchCase(
                                                        null,
                                                        List.of(
                                                                new QinIrLocalDeclarationStatement("value", new QinIrStringLiteral("fallback")),
                                                                new QinIrBreakStatement(null)))))),
                                List.of(),
                                null,
                                false)))),
                List.of());

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("case \"a\": {"), "first switch case block scope");
        require(generated.contains("case \"b\": {"), "second switch case block scope");
        require(generated.contains("default: {"), "default switch case block scope");
        require(!generated.contains("case \"a\":\n      let value"), "bare case lexical declaration");

        Path root = Files.createTempDirectory("qin-js-backend-switch-case-scope-");
        Path generatedFile = root.resolve("switch-case-scope.mjs");
        Files.writeString(generatedFile, generated, StandardCharsets.UTF_8);
        Process process = new ProcessBuilder("node", "--check", generatedFile.toString())
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("Generated switch JavaScript failed syntax check:\n" + output);
        }
        System.out.println("QinJsBackendSwitchCaseScopeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
