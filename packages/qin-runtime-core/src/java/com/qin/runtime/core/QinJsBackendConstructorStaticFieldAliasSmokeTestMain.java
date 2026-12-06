package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinJsBackendConstructorStaticFieldAliasSmokeTestMain {
    private QinJsBackendConstructorStaticFieldAliasSmokeTestMain() {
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
                        "ConstructorStaticFieldAliasBox",
                        null,
                        List.of(),
                        List.of(
                                new QinIrFieldDeclaration(
                                        "DEFAULT_VALUE",
                                        QinIrTypeRef.stringType(),
                                        List.of(),
                                        new QinIrStringLiteral("static-value"),
                                        true),
                                new QinIrFieldDeclaration(
                                        "copy",
                                        QinIrTypeRef.stringType(),
                                        List.of(),
                                        new QinIrIdentifierReference("DEFAULT_VALUE"))),
                        List.of())),
                List.of());

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("demo_ConstructorStaticFieldAliasBox.__qin_field_DEFAULT_VALUE"),
                "constructor field initializer owner-qualified static field");
        require(!generated.contains("this.__qin_field_copy = DEFAULT_VALUE"),
                "constructor field initializer does not emit bare static field");

        Path root = Files.createTempDirectory("qin-js-backend-constructor-static-field-alias-");
        Path generatedFile = root.resolve("constructor-static-field-alias.mjs");
        Files.writeString(
                generatedFile,
                generated + "\n"
                        + "const box = new demo_ConstructorStaticFieldAliasBox();\n"
                        + "if (box.__qin_field_copy !== 'static-value') throw new Error('constructor static field alias failed');\n",
                StandardCharsets.UTF_8);

        Process process = new ProcessBuilder("node", generatedFile.toString())
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("Generated constructor static-field JavaScript failed:\n" + output);
        }
        System.out.println("QinJsBackendConstructorStaticFieldAliasSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
