package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrArrayCreationExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrJavaMethodReferenceExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java new T[n] initializers keep their declared length and Java defaults in generated TS.
 */
public final class QinJsBackendJavaArrayCreationSmokeTestMain {
    private QinJsBackendJavaArrayCreationSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration holder = new QinIrClassDeclaration(
                "probe",
                "ArrayHolder",
                null,
                List.of(),
                List.of(),
                List.of(
                        field("refs", QinIrTypeRef.classType("[Ljava.lang.Object;"),
                                new QinIrArrayCreationExpression(
                                        QinIrTypeRef.classType("java.lang.Object"),
                                        List.of(new QinIrNumberLiteral(2)),
                                        0)),
                        field("counts", QinIrTypeRef.classType("[I"),
                                new QinIrArrayCreationExpression(
                                        QinIrTypeRef.intType(),
                                        List.of(new QinIrNumberLiteral(3)),
                                        0)),
                        field("flags", QinIrTypeRef.classType("[Z"),
                                new QinIrArrayCreationExpression(
                                        QinIrTypeRef.booleanType(),
                                        List.of(new QinIrNumberLiteral(4)),
                                        0)),
                        field("names", QinIrTypeRef.classType("[[Ljava.lang.String;"),
                                new QinIrArrayCreationExpression(
                                        QinIrTypeRef.stringType(),
                                        List.of(new QinIrNumberLiteral(1)),
                                        1)),
                        field("matrix", QinIrTypeRef.classType("[[I"),
                                new QinIrArrayCreationExpression(
                                        QinIrTypeRef.intType(),
                                        List.of(new QinIrNumberLiteral(2)),
                                        1))),
                List.of(new QinIrMethodDeclaration(
                        "intMatrixFactory",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        new QinIrJavaMethodReferenceExpression("int[][]", "int[][]", "new"),
                        null,
                        true)),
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

        require(ts.contains("this.__qin_field_refs = Array.from({ length: 2.0 }, () => null);"),
                "Object[] length/default");
        require(ts.contains("this.__qin_field_counts = Array.from({ length: 3.0 }, () => 0);"),
                "int[] length/default");
        require(ts.contains("this.__qin_field_flags = Array.from({ length: 4.0 }, () => false);"),
                "boolean[] length/default");
        require(ts.contains("this.__qin_field_names = Array.from({ length: 1.0 }, () => null);"),
                "String[][] trailing empty dimension default");
        require(ts.contains("__qin_field_names: string[][] | null"),
                "String[][] type annotation");
        require(ts.contains("__qin_field_matrix: number[][] | null"),
                "int[][] type annotation");
        require(!ts.contains("__qin_field_names: any[] | null"),
                "String[][] must not collapse to any[]");
        require(!ts.contains("__qin_field_matrix: any[] | null"),
                "int[][] must not collapse to any[]");
        require(ts.contains("static intMatrixFactory(): any {"),
                "int[][]::new method reference method");
        require(ts.contains("return ((...__qin_args) => __qin_java_new_array__(\"int[][]\", (__qin_args.length === 0 ? 0 : Number(__qin_args[0]))));"),
                "int[][]::new method reference array factory");
        require(!ts.contains("new null"),
                "array constructor method reference must not emit new null");
        if (ts.contains("this.__qin_field_refs = [];")
                || ts.contains("this.__qin_field_counts = [];")
                || ts.contains("this.__qin_field_flags = [];")
                || ts.contains("this.__qin_field_names = [];")) {
            throw new IllegalStateException("Java array creation must not be emitted as []:\n" + ts);
        }

        System.out.println("QinJsBackendJavaArrayCreationSmokeTestMain OK");
    }

    private static QinIrFieldDeclaration field(
            String name,
            QinIrTypeRef type,
            QinIrArrayCreationExpression initializer) {
        return new QinIrFieldDeclaration(
                name,
                type,
                List.<QinIrAnnotation>of(),
                initializer);
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
