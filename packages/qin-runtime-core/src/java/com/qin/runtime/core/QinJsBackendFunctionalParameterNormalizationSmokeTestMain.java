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

import java.util.List;

public final class QinJsBackendFunctionalParameterNormalizationSmokeTestMain {
    private QinJsBackendFunctionalParameterNormalizationSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrMethodDeclaration method = new QinIrMethodDeclaration(
                "apply",
                QinIrTypeRef.stringType(),
                List.of(new QinIrParameter(
                        "computer",
                        QinIrTypeRef.classType("java.util.function.Function"),
                        List.of())),
                List.of(),
                new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("computer"),
                        "apply",
                        List.of(new QinIrStringLiteral("ok"))));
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
                        "FunctionalBox",
                        null,
                        List.of(),
                        List.of(),
                        List.of(method))));

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("const __qin_functional_computer_0 = __qin_java_functional(computer);"),
                "functional parameter alias");
        require(!generated.contains("computer = __qin_java_functional(computer);"),
                "parameter rebinding");
        System.out.println("QinJsBackendFunctionalParameterNormalizationSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
