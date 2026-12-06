package com.qin.runtime.core;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

public final class QinModuleClassDeclarationIndexCompletenessSmokeTestMain {
    private QinModuleClassDeclarationIndexCompletenessSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration shell = new QinIrClassDeclaration(
                null,
                "IndexedConstructorCompletenessProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "helperOne",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                null),
                        new QinIrMethodDeclaration(
                                "helperTwo",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                null),
                        new QinIrMethodDeclaration(
                                "helperThree",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                null)));
        QinIrClassDeclaration full = new QinIrClassDeclaration(
                null,
                "IndexedConstructorCompletenessProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "__qin_args",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                true)),
                        List.of(),
                        null)));

        requireSame(
                full,
                QinInMemoryJvmRunner.chooseModuleDeclarationIndexValue(shell, full),
                "full declaration should replace shell");
        requireSame(
                full,
                QinInMemoryJvmRunner.chooseModuleDeclarationIndexValue(full, shell),
                "shell declaration must not replace full declaration");
        System.out.println("QinModuleClassDeclarationIndexCompletenessSmokeTestMain OK");
    }

    private static void requireSame(Object expected, Object actual, String message) {
        if (actual != expected) {
            throw new IllegalStateException(message + ": " + actual);
        }
    }
}
