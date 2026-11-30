package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeKind;

public final class QinConstructorFieldTypeSmokeTestMain {
    public static void main(String[] args) {
        QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                function normalize(value: string): string { return value; }
                class ExplicitFieldTypes {
                    id: string;
                    count: number;
                    active: boolean;
                    constructor(id: string) {
                        this.id = normalize(id);
                        this.count = Number("1");
                        this.active = Boolean("yes");
                    }
                }
                """);
        QinIrClassDeclaration owner = program.classDeclarations().stream()
                .filter(declaration -> declaration.simpleName().equals("ExplicitFieldTypes"))
                .findFirst().orElseThrow();
        assertType(owner, "id", QinIrTypeKind.STRING);
        assertType(owner, "count", QinIrTypeKind.DOUBLE);
        assertType(owner, "active", QinIrTypeKind.BOOLEAN);
        System.out.println("QinConstructorFieldTypeSmokeTestMain OK");
    }

    private static void assertType(QinIrClassDeclaration owner, String fieldName, QinIrTypeKind expected) {
        QinIrFieldDeclaration field = owner.fields().stream()
                .filter(candidate -> candidate.name().equals(fieldName)).findFirst().orElseThrow();
        if (field.type().kind() != expected) {
            throw new AssertionError(fieldName + " lost declared type " + expected + ", got " + field.type());
        }
    }
}
