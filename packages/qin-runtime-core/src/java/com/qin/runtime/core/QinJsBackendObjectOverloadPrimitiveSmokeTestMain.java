package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinJsBackendObjectOverloadPrimitiveSmokeTestMain {
    private QinJsBackendObjectOverloadPrimitiveSmokeTestMain() {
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
                        "ObjectOverloadBox",
                        null,
                        List.of(),
                        List.of(),
                        List.of(
                                new QinIrMethodDeclaration(
                                        "call",
                                        QinIrTypeRef.stringType(),
                                        List.of(new QinIrParameter("name", QinIrTypeRef.stringType(), List.of())),
                                        List.of(),
                                        new QinIrStringLiteral("one"),
                                        null,
                                        true),
                                new QinIrMethodDeclaration(
                                        "call",
                                        QinIrTypeRef.stringType(),
                                        List.of(
                                                new QinIrParameter("name", QinIrTypeRef.stringType(), List.of()),
                                                new QinIrParameter("variantKey", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                                        List.of(),
                                        new QinIrStringLiteral("object"),
                                        null,
                                        true),
                                new QinIrMethodDeclaration(
                                        "hash",
                                        QinIrTypeRef.intType(),
                                        List.of(new QinIrParameter("variantKey", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                                        List.of(),
                                        new QinIrInstanceMethodCallExpression(
                                                new QinIrIdentifierReference("variantKey"),
                                                "java.lang.Object",
                                                "hashCode",
                                                List.of()),
                                        null,
                                        true)))),
                List.of());

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("typeof __qin_args[1] !== \"undefined\""),
                "java.lang.Object overload guard admits primitive values");
        require(!generated.contains("__qin_instanceof__(__qin_args[1], Object)"),
                "java.lang.Object overload guard does not use JS Object instanceof");
        require(generated.contains("__qin_java_value_hash_code__(variantKey)"),
                "java.lang.Object hashCode lowers through primitive-safe helper");

        Path root = Files.createTempDirectory("qin-js-backend-object-overload-primitive-");
        Path generatedFile = root.resolve("object-overload-primitive.mjs");
        Files.writeString(
                generatedFile,
                generated + "\n"
                        + "if (demo_ObjectOverloadBox.call('rule') !== 'one') throw new Error('single overload failed');\n"
                        + "if (demo_ObjectOverloadBox.call('rule', 1) !== 'object') throw new Error('number Object overload failed');\n"
                        + "if (demo_ObjectOverloadBox.call('rule', true) !== 'object') throw new Error('boolean Object overload failed');\n"
                        + "if (demo_ObjectOverloadBox.call('rule', 'variant') !== 'object') throw new Error('string Object overload failed');\n"
                        + "if (typeof demo_ObjectOverloadBox.hash('variant') !== 'number') throw new Error('string Object hash failed');\n",
                StandardCharsets.UTF_8);

        Process process = new ProcessBuilder("node", generatedFile.toString())
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("Generated overload JavaScript failed:\n" + output);
        }
        System.out.println("QinJsBackendObjectOverloadPrimitiveSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
