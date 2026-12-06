package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrExpressionStatement;
import com.qin.lang.ir.QinIrJavaMethodReferenceExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

public final class QinJsBackendGeneratedClassMethodReferenceAritySmokeTestMain {
    private QinJsBackendGeneratedClassMethodReferenceAritySmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration activeRuleInvocations = new QinIrClassDeclaration(
                "com.subhuti.parser",
                "SubhutiParserState$ActiveRuleInvocations",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "clear",
                        QinIrTypeRef.voidType(),
                        List.of(),
                        List.of(),
                        null)),
                List.of(),
                false);
        QinIrProgram program = new QinIrProgram(
                List.of(new QinIrConstDeclaration(
                        "clearInvocations",
                        new QinIrJavaMethodReferenceExpression(
                                "ActiveRuleInvocations",
                                activeRuleInvocations.binaryName(),
                                "clear"))),
                List.<QinIrExpressionStatement>of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(activeRuleInvocations));

        String generated = new QinJsBackend().compileProgram(program);
        String expected = "return __qin_receiver.clear(...__qin_args.slice(1, 1));";
        if (!generated.contains(expected)) {
            throw new IllegalStateException("Expected generated class method reference arity trim: " + expected
                    + "\nGenerated:\n" + generated);
        }
        if (generated.contains("return __qin_receiver.clear(...__qin_args.slice(1));")) {
            throw new IllegalStateException("Generated method reference still forwards callback metadata");
        }
        System.out.println("QinJsBackendGeneratedClassMethodReferenceAritySmokeTestMain OK");
    }
}
