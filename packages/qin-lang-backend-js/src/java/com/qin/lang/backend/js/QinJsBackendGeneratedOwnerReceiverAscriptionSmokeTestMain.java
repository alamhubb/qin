package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

public final class QinJsBackendGeneratedOwnerReceiverAscriptionSmokeTestMain {
    private QinJsBackendGeneratedOwnerReceiverAscriptionSmokeTestMain() {
    }

    public static void main(String[] args) {
        List<QinIrFieldDeclaration> noFields = List.of();
        List<QinIrMethodDeclaration> tokenMethods = List.of(new QinIrMethodDeclaration(
                "Dot",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                null,
                List.of(),
                List.of(),
                null,
                false));
        QinIrClassDeclaration tokenConsumer = new QinIrClassDeclaration(
                "com.slime.parser.consumer",
                "SlimeTokenConsumer",
                null,
                List.of(),
                List.of(),
                noFields,
                tokenMethods,
                List.of(),
                false);
        List<QinIrFieldDeclaration> parserFields = List.of(new QinIrFieldDeclaration(
                "__qin_field_tokenConsumer",
                QinIrTypeRef.classType("com.subhuti.lookahead.SubhutiTokenConsumer"),
                List.of(),
                null,
                false));
        QinIrStatementExpression firstDot = new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                new QinIrPropertyAccessExpression(
                        new QinIrThisExpression(),
                        "__qin_field_tokenConsumer"),
                "com.slime.parser.consumer.SlimeTokenConsumer",
                "Dot",
                List.of()));
        QinIrStatementExpression secondDot = new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                new QinIrPropertyAccessExpression(
                        new QinIrThisExpression(),
                        "__qin_field_tokenConsumer"),
                "com.slime.parser.consumer.SlimeTokenConsumer",
                "Dot",
                List.of()));
        List<QinIrMethodDeclaration> parserMethods = List.of(new QinIrMethodDeclaration(
                "run",
                QinIrTypeRef.voidType(),
                List.of(),
                List.of(),
                null,
                List.of(firstDot, secondDot),
                List.of(),
                null,
                false));
        QinIrClassDeclaration parser = new QinIrClassDeclaration(
                "probe",
                "ParserProbe",
                null,
                List.of(),
                List.of(),
                parserFields,
                parserMethods,
                List.of(),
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
                List.of(tokenConsumer, parser));
        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        if (!ts.contains("const __qin_typed_receiver_1: com_slime_parser_consumer_SlimeTokenConsumer =")
                || !ts.contains("__qin_typed_receiver_1.Dot();")
                || !ts.contains("const __qin_typed_receiver_2: com_slime_parser_consumer_SlimeTokenConsumer =")
                || !ts.contains("__qin_typed_receiver_2.Dot();")) {
            throw new IllegalStateException("Expected generated owner receiver ascription, got:\n" + ts);
        }

        System.out.println("QinJsBackendGeneratedOwnerReceiverAscriptionSmokeTestMain OK");
    }
}
