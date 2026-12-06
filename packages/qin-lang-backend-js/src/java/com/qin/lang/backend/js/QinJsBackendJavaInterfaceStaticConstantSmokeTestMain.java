package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java interface constants initialize inside the generated TS class body,
 * so the JVM declaration class can assign final fields from its own <clinit>.
 */
public final class QinJsBackendJavaInterfaceStaticConstantSmokeTestMain {
    private QinJsBackendJavaInterfaceStaticConstantSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                "probe",
                "Plan",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "UNAVAILABLE",
                        QinIrTypeRef.intType(),
                        List.<QinIrAnnotation>of(),
                        new QinIrBuiltinCallExpression(
                                "Global",
                                "__qin_binary__",
                                List.of(
                                        new QinIrStringLiteral("-"),
                                        new QinIrNumberLiteral(0),
                                        new QinIrNumberLiteral(1))),
                        true)),
                List.of(),
                List.of(),
                false,
                true);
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
                List.of(declaration));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());

        require(ts.contains("static __qin_field_UNAVAILABLE: number | null = __qin_binary__(\"-\", 0.0, 1.0) as any;"),
                "interface constant inline initializer");
        require(!ts.contains("probe_Plan.__qin_field_UNAVAILABLE ="),
                "interface constant must not be emitted as a top-level final-field assignment");

        System.out.println("QinJsBackendJavaInterfaceStaticConstantSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
