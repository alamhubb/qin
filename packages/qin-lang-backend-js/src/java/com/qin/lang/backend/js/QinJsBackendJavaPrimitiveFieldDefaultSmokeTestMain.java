package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java primitive fields without explicit initializers keep Java default values in generated TS.
 */
public final class QinJsBackendJavaPrimitiveFieldDefaultSmokeTestMain {
    private QinJsBackendJavaPrimitiveFieldDefaultSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration holder = new QinIrClassDeclaration(
                "probe",
                "PrimitiveDefaults",
                null,
                List.of(),
                List.of(),
                List.of(
                        new QinIrFieldDeclaration(
                                "count",
                                QinIrTypeRef.intType(),
                                List.<QinIrAnnotation>of(),
                                null),
                        new QinIrFieldDeclaration(
                                "ready",
                                QinIrTypeRef.booleanType(),
                                List.<QinIrAnnotation>of(),
                                null),
                        new QinIrFieldDeclaration(
                                "ratio",
                                QinIrTypeRef.doubleType(),
                                List.<QinIrAnnotation>of(),
                                null),
                        new QinIrFieldDeclaration(
                                "sharedCount",
                                QinIrTypeRef.intType(),
                                List.<QinIrAnnotation>of(),
                                null,
                                true)),
                List.of(),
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

        require(ts.contains("__qin_field_count: number | null = 0 as any;"), "int field declaration default");
        require(ts.contains("__qin_field_ready: boolean | null = false as any;"), "boolean field declaration default");
        require(ts.contains("__qin_field_ratio: number | null = 0 as any;"), "double field declaration default");
        require(ts.contains("static __qin_field_sharedCount: number | null = 0 as any;"),
                "static int field declaration default");
        require(ts.contains("this.__qin_field_count = 0;"), "int constructor default");
        require(ts.contains("this.__qin_field_ready = false;"), "boolean constructor default");
        require(ts.contains("this.__qin_field_ratio = 0;"), "double constructor default");
        require(ts.contains("probe_PrimitiveDefaults.__qin_field_sharedCount = 0;"), "static int initializer default");
        if (ts.contains("this.__qin_field_count = null;")
                || ts.contains("this.__qin_field_ready = null;")
                || ts.contains("this.__qin_field_ratio = null;")
                || ts.contains("probe_PrimitiveDefaults.__qin_field_sharedCount = null;")) {
            throw new IllegalStateException("Primitive defaults must not be emitted as null:\n" + ts);
        }

        System.out.println("QinJsBackendJavaPrimitiveFieldDefaultSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
