package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaImport;
import com.qin.lang.ir.QinIrJavaInstanceofPatternExpression;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;

import java.util.List;

public final class QinJsBackendJavaNumberOwnerSmokeTestMain {
    private QinJsBackendJavaNumberOwnerSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrProgram program = new QinIrProgram(
                List.of(
                        new QinIrConstDeclaration(
                                "isNumber",
                                new QinIrJavaInstanceofPatternExpression(
                                        new QinIrNumberLiteral(7),
                                        "Number",
                                        "java.lang.Number",
                                        "number")),
                        new QinIrConstDeclaration(
                                "intValue",
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("number"),
                                        "java.lang.Number",
                                        "intValue",
                                        List.of()))),
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        new QinIrJavaImport(
                                "java:java.lang",
                                "Number",
                                "Number",
                                "java.lang.Number")),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("const __QinJavaLangNumber = {"),
                "Number runtime shim");
        require(!generated.contains("const Number = __QinJavaLangNumber;"), "no Number global shadow alias");
        require(generated.contains("__qin_instanceof__(__qin_pattern_value, __QinJavaLangNumber)"),
                "Number instanceof");
        require(generated.contains("__QinJavaLangNumber.intValue(number)"), "Number intValue bridge");
        System.out.println("QinJsBackendJavaNumberOwnerSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
