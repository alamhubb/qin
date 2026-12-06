package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

public final class QinJsBackendClassCastExceptionOwnerSmokeTestMain {
    private QinJsBackendClassCastExceptionOwnerSmokeTestMain() {
    }

    public static void main(String[] args) {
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
                        "ClassCastExceptionOwnerBox",
                        null,
                        List.of(),
                        List.of(),
                        List.of(new QinIrMethodDeclaration(
                                "error",
                                QinIrTypeRef.classType("java.lang.ClassCastException"),
                                List.of(),
                                List.of(),
                                new QinIrJavaNewExpression(
                                        "ClassCastException",
                                        "java.lang.ClassCastException",
                                        List.of(new QinIrStringLiteral("bad cast"))))))),
                List.of());

        String generated = new QinJsBackend().compileProgramWithExternalJavaSdk(program, Set.of());
        require(generated.contains("__QinJavaLangClassCastException"),
                "ClassCastException external Java SDK import");
        require(!generated.contains("JS backend does not support Java interop owner yet"),
                "ClassCastException owner admission");
        System.out.println("QinJsBackendClassCastExceptionOwnerSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
