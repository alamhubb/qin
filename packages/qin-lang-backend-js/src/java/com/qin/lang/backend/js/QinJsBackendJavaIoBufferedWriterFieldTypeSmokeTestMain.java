package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrTryResource;
import com.qin.lang.ir.QinIrTryStatement;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java IO facade field types survive Java IR -> generated TypeScript.
 */
public final class QinJsBackendJavaIoBufferedWriterFieldTypeSmokeTestMain {
    private QinJsBackendJavaIoBufferedWriterFieldTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrTypeRef writerType = QinIrTypeRef.classType("java.io.BufferedWriter");
        QinIrTypeRef dataOutputType = QinIrTypeRef.classType("java.io.DataOutputStream");
        QinIrClassDeclaration logWriter = new QinIrClassDeclaration(
                "com.subhuti.debug",
                "FileLogWriterFieldTypeProbe",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "writer",
                        writerType,
                        List.<QinIrAnnotation>of(),
                        null)),
                List.of(
                        new QinIrMethodDeclaration(
                                "getWriter",
                                writerType,
                                List.of(),
                                List.<QinIrAnnotation>of(),
                                new QinIrPropertyAccessExpression(new QinIrThisExpression(), "writer")),
                        new QinIrMethodDeclaration(
                                "setWriter",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter("writer", writerType, List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrPropertyAccessExpression(new QinIrThisExpression(), "writer")),
                        new QinIrMethodDeclaration(
                                "encode",
                                QinIrTypeRef.voidType(),
                                List.of(),
                                List.<QinIrAnnotation>of(),
                                null,
                                List.of(new QinIrTryStatement(
                                        List.of(new QinIrTryResource(
                                                "output",
                                                dataOutputType,
                                                new QinIrJavaNewExpression(
                                                        "DataOutputStream",
                                                        "java.io.DataOutputStream",
                                                        List.of(new QinIrJavaNewExpression(
                                                                "ByteArrayOutputStream",
                                                                "java.io.ByteArrayOutputStream",
                                                                List.of()))),
                                                null)),
                                        List.of(),
                                        List.of(),
                                        List.of())),
                                List.of(),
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
                List.of(logWriter));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(ts.contains("__qin_field_writer: __QinJavaIoBufferedWriter | null = null as any;"),
                "writer field TS type");
        require(ts.contains("getWriter(): __QinJavaIoBufferedWriter {"),
                "getWriter return TS type");
        require(ts.contains("setWriter(writer: __QinJavaIoBufferedWriter): void {"),
                "setWriter parameter TS type");
        require(ts.contains("let output: __QinJavaIoDataOutputStream | null = null;"),
                "try-with-resources DataOutputStream local TS type");
        require(ts.contains("__QinJavaIoBufferedWriter"),
                "BufferedWriter facade import");
        require(!ts.contains("let output = null;"), "no dynamic try-with-resources output local type");

        System.out.println("QinJsBackendJavaIoBufferedWriterFieldTypeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
