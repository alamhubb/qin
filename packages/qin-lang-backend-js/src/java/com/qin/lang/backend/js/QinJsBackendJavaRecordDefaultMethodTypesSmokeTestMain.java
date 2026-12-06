package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves generated Java record default methods carry static TS signatures.
 */
public final class QinJsBackendJavaRecordDefaultMethodTypesSmokeTestMain {
    private QinJsBackendJavaRecordDefaultMethodTypesSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration record = new QinIrClassDeclaration(
                "probe",
                "RecordDefaultTypes",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "name",
                        QinIrTypeRef.stringType(),
                        List.<QinIrAnnotation>of(),
                        null)),
                List.of(),
                List.of(),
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
                List.of(record));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());

        require(ts.contains("equals(other: any): boolean {"), "record equals boolean signature");
        require(ts.contains("hashCode(): number {"), "record hashCode number signature");
        require(ts.contains("toString(): string {"), "record toString string signature");
        System.out.println("QinJsBackendJavaRecordDefaultMethodTypesSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
