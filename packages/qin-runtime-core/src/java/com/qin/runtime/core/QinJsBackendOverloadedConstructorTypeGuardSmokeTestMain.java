package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.backend.js.QinTsBackend;
import com.qin.lang.ir.QinIrAssignmentExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinJsBackendOverloadedConstructorTypeGuardSmokeTestMain {
    private QinJsBackendOverloadedConstructorTypeGuardSmokeTestMain() {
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
                        "OverloadedConstructorBox",
                        null,
                        List.of(),
                        List.of(new QinIrFieldDeclaration(
                                "selected",
                                QinIrTypeRef.stringType(),
                                List.of(),
                                null)),
                        List.of(
                                noArgDelegatingConstructor(),
                                constructor(
                                        QinIrTypeRef.stringType(),
                                        "value",
                                        "string"),
                                constructor(
                                        QinIrTypeRef.classType("java.lang.Object"),
                                        "value",
                                        "object")))),
                List.of());

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("__qin_constructor_demo_OverloadedConstructorBox_0_0"),
                "no-arg constructor initializer is unique");
        require(generated.contains("__qin_constructor_demo_OverloadedConstructorBox_1_1"),
                "first same-arity constructor initializer is unique");
        require(generated.contains("__qin_constructor_demo_OverloadedConstructorBox_1_2"),
                "second same-arity constructor initializer is unique");
        require(generated.contains("__qin_delegate_args.length === 1")
                        && generated.contains("this.__qin_constructor_demo_OverloadedConstructorBox_1_1(...__qin_delegate_args)")
                        && generated.contains("this.__qin_constructor_demo_OverloadedConstructorBox_1_2(...__qin_delegate_args)"),
                "this-constructor delegation uses same-arity type guarded dispatcher");
        require(generated.contains("typeof __qin_args[0] === \"string\""),
                "string constructor type guard");
        require(generated.contains("typeof __qin_args[0] !== \"undefined\""),
                "Object constructor type guard");

        String typedReceiverGenerated = new QinTsBackend().compileProgram(typedReceiverProgram());
        require(typedReceiverGenerated.contains("this.__qin_constructor_demo_TypedConstructorBox_1_1(...__qin_delegate_args)"),
                "typed this-constructor delegation uses constructor helper");
        require(!typedReceiverGenerated.contains(".__qin_typed_receiver_")
                        && !typedReceiverGenerated.contains(".constructor(\"delegated\")"),
                "typed this-constructor delegation does not emit dynamic constructor method call");

        Path root = Files.createTempDirectory("qin-js-backend-overloaded-constructor-type-guard-");
        Path generatedFile = root.resolve("overloaded-constructor-type-guard.mjs");
        Files.writeString(
                generatedFile,
                generated + "\n"
                        + "const stringBox = new demo_OverloadedConstructorBox('text');\n"
                        + "const objectBox = new demo_OverloadedConstructorBox(7);\n"
                        + "const delegatedBox = new demo_OverloadedConstructorBox();\n"
                        + "if (stringBox.__qin_field_selected !== 'string') throw new Error('string constructor dispatch failed');\n"
                        + "if (objectBox.__qin_field_selected !== 'object') throw new Error('Object constructor dispatch failed');\n"
                        + "if (delegatedBox.__qin_field_selected !== 'string') throw new Error('delegating constructor dispatch failed');\n",
                StandardCharsets.UTF_8);

        Process process = new ProcessBuilder("node", generatedFile.toString())
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("Generated overloaded-constructor JavaScript failed:\n" + output);
        }
        System.out.println("QinJsBackendOverloadedConstructorTypeGuardSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration constructor(QinIrTypeRef parameterType, String parameterName, String selected) {
        return new QinIrMethodDeclaration(
                "constructor",
                QinIrTypeRef.voidType(),
                List.of(new QinIrParameter(parameterName, parameterType, List.of())),
                List.of(),
                null,
                List.of(new QinIrStatementExpression(new QinIrAssignmentExpression(
                        new QinIrPropertyAccessExpression(new QinIrThisExpression(), "selected"),
                        "=",
                        new QinIrStringLiteral(selected)))),
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration noArgDelegatingConstructor() {
        return new QinIrMethodDeclaration(
                "constructor",
                QinIrTypeRef.voidType(),
                List.of(),
                List.of(),
                new QinIrInstanceMethodCallExpression(
                        new QinIrThisExpression(),
                        "constructor",
                        List.of(new QinIrStringLiteral("delegated"))),
                List.of(),
                List.of(),
                null,
                false);
    }

    private static QinIrProgram typedReceiverProgram() {
        return new QinIrProgram(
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
                        "TypedConstructorBox",
                        null,
                        List.of(),
                        List.of(new QinIrFieldDeclaration(
                                "selected",
                                QinIrTypeRef.stringType(),
                                List.of(),
                                null)),
                        List.of(
                                new QinIrMethodDeclaration(
                                        "constructor",
                                        QinIrTypeRef.voidType(),
                                        List.of(),
                                        List.of(),
                                        null,
                                        List.of(new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                                                new QinIrThisExpression(),
                                                "demo.TypedConstructorBox",
                                                "constructor",
                                                List.of(new QinIrStringLiteral("delegated"))))),
                                        List.of(),
                                        null,
                                        false),
                                constructor(
                                        QinIrTypeRef.stringType(),
                                        "value",
                                        "string")))),
                List.of());
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
