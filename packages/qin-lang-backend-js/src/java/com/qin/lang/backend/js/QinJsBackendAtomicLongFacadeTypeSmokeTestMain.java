package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java SDK facade objects that inherit Number are not emitted as TypeScript number fields.
 */
public final class QinJsBackendAtomicLongFacadeTypeSmokeTestMain {
    private QinJsBackendAtomicLongFacadeTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration holder = new QinIrClassDeclaration(
                "probe",
                "AtomicLongHolder",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "NEXT_GRAMMAR_ID",
                        QinIrTypeRef.classType("java.util.concurrent.atomic.AtomicLong"),
                        List.<QinIrAnnotation>of(),
                        new QinIrJavaNewExpression(
                                "AtomicLong",
                                "java.util.concurrent.atomic.AtomicLong",
                                List.of()),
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

        String expectedType = "static __qin_field_NEXT_GRAMMAR_ID: __QinJavaUtilConcurrentAtomicLong | null";
        if (!ts.contains(expectedType)) {
            throw new IllegalStateException("Expected AtomicLong facade field type, generated:\n" + ts);
        }
        if (ts.contains("static __qin_field_NEXT_GRAMMAR_ID: number | null")) {
            throw new IllegalStateException("AtomicLong must not be emitted as number, generated:\n" + ts);
        }
        if (!ts.contains("__QinJavaUtilConcurrentAtomicLong")) {
            throw new IllegalStateException("Expected AtomicLong facade import/reference, generated:\n" + ts);
        }

        System.out.println("QinJsBackendAtomicLongFacadeTypeSmokeTestMain passed");
    }
}
