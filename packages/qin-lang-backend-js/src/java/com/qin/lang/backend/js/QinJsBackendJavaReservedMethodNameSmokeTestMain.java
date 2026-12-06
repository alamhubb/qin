package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java method names that are reserved as JS bindings stay source-isomorphic as class members.
 */
public final class QinJsBackendJavaReservedMethodNameSmokeTestMain {
    private QinJsBackendJavaReservedMethodNameSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration holder = new QinIrClassDeclaration(
                "probe",
                "ReservedMethodNames",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "arguments",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.<QinIrAnnotation>of(),
                        new QinIrStringLiteral("ok"))),
                List.of(),
                false,
                false);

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
                List.of(holder));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());

        require(ts.contains("arguments()"), "Java member method name arguments() should be preserved");
        require(!ts.contains("__qin_arguments():"), "Java member method name must not use JS binding escape");

        System.out.println("QinJsBackendJavaReservedMethodNameSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
