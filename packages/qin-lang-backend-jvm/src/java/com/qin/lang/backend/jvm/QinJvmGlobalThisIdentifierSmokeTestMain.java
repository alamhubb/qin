package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;

/**
 * Proves the JVM declaration emitter admits the standard JS globalThis object
 * as a Qin runtime global on generated SDK/module-class paths.
 */
public final class QinJvmGlobalThisIdentifierSmokeTestMain {
    private QinJvmGlobalThisIdentifierSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "UsesGlobalThis",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "read",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        new QinIrIdentifierReference("globalThis"))));
        byte[] classBytes = new QinJvmDeclarationClassEmitter().compileSingleClass(
                new QinIrProgram(
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(declaration)),
                declaration.binaryName());
        if (classBytes.length == 0) {
            throw new IllegalStateException("Missing UsesGlobalThis class bytes");
        }
        System.out.println("QinJvmGlobalThisIdentifierSmokeTestMain passed.");
    }
}
