package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

public final class QinJsBackendSubhutiSuperRawOverloadBridgeSmokeTestMain {
    private QinJsBackendSubhutiSuperRawOverloadBridgeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrAnnotation subhutiRule = new QinIrAnnotation("com.subhuti.parser.SubhutiRule", List.of());
        QinIrAnnotation staticGrammarOnly =
                new QinIrAnnotation("com.subhuti.parser.SubhutiStaticGrammarOnly", List.of());
        QinIrParameter params = new QinIrParameter("params", QinIrTypeRef.classType("java.lang.Object"), List.of());

        assertGeneratedBridgeCall(subhutiRule, params);
        assertSourceOverloadBridgeCall(subhutiRule, params);
        assertDirectStaticGrammarOnlySuperCallWins(subhutiRule, staticGrammarOnly, params);
        assertSubhutiWrapperUsesStaticInlineFunctional(subhutiRule);

        System.out.println("QinJsBackendSubhutiSuperRawOverloadBridgeSmokeTestMain OK");
    }

    private static void assertGeneratedBridgeCall(QinIrAnnotation subhutiRule, QinIrParameter params) {
        QinIrClassDeclaration baseParser = new QinIrClassDeclaration(
                "probe",
                "BaseParser",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "__qin_overload_PrimaryExpression_1_0",
                        QinIrTypeRef.voidType(),
                        List.of(params),
                        List.of(subhutiRule),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of(),
                false);
        QinIrClassDeclaration middleParser = new QinIrClassDeclaration(
                "probe",
                "MiddleParser",
                QinIrTypeRef.classType("probe.BaseParser"),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "PrimaryExpression",
                        QinIrTypeRef.voidType(),
                        List.of(params),
                        List.of(subhutiRule),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of(),
                false);
        QinIrClassDeclaration childParser = new QinIrClassDeclaration(
                "probe",
                "ChildParser",
                QinIrTypeRef.classType("probe.MiddleParser"),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "PrimaryExpression",
                        QinIrTypeRef.voidType(),
                        List.of(params),
                        List.of(subhutiRule),
                        null,
                        List.of(new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("super"),
                                "PrimaryExpression",
                                List.of(new QinIrIdentifierReference("params"))))),
                        List.of(),
                        null,
                        false)),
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
                List.of(baseParser, middleParser, childParser));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(
                ts.contains("super.__qin_subhuti_raw___qin_overload_PrimaryExpression_1_0(params);"),
                "super raw call should target the unique inherited overload bridge");
        require(
                !ts.contains("super.__qin_subhuti_raw_PrimaryExpression(params);"),
                "super raw call must not target the dispatcher-shaped raw method");
    }

    private static void assertSourceOverloadBridgeCall(QinIrAnnotation subhutiRule, QinIrParameter params) {
        QinIrClassDeclaration baseParser = new QinIrClassDeclaration(
                "probe",
                "SourceOverloadBaseParser",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "PrimaryExpression",
                                QinIrTypeRef.voidType(),
                                List.of(params),
                                List.of(subhutiRule),
                                null,
                                List.of(),
                                List.of(),
                                null,
                                false),
                        new QinIrMethodDeclaration(
                                "PrimaryExpression",
                                QinIrTypeRef.voidType(),
                                List.of(),
                                List.of(subhutiRule),
                                null,
                                List.of(),
                                List.of(),
                                null,
                                false)),
                List.of(),
                false);
        QinIrClassDeclaration middleParser = new QinIrClassDeclaration(
                "probe",
                "SourceOverloadMiddleParser",
                QinIrTypeRef.classType("probe.SourceOverloadBaseParser"),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "PrimaryExpression",
                        QinIrTypeRef.voidType(),
                        List.of(params),
                        List.of(subhutiRule),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of(),
                false);
        QinIrClassDeclaration childParser = new QinIrClassDeclaration(
                "probe",
                "SourceOverloadChildParser",
                QinIrTypeRef.classType("probe.SourceOverloadMiddleParser"),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "PrimaryExpression",
                        QinIrTypeRef.voidType(),
                        List.of(params),
                        List.of(subhutiRule),
                        null,
                        List.of(new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("super"),
                                "PrimaryExpression",
                                List.of(new QinIrIdentifierReference("params"))))),
                        List.of(),
                        null,
                        false)),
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
                List.of(baseParser, middleParser, childParser));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(
                ts.contains("super.__qin_subhuti_raw___qin_overload_PrimaryExpression_1_0(params);"),
                "super raw call should target the inherited source overload implementation");
        require(
                !ts.contains("super.__qin_subhuti_raw_PrimaryExpression(params);"),
                "super raw call must not target an intermediate dispatcher-shaped raw method");
    }

    private static void assertDirectStaticGrammarOnlySuperCallWins(
            QinIrAnnotation subhutiRule,
            QinIrAnnotation staticGrammarOnly,
            QinIrParameter params) {
        QinIrClassDeclaration baseParser = new QinIrClassDeclaration(
                "probe",
                "StaticOnlyBaseParser",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "__qin_overload_PrimaryExpression_1_0",
                        QinIrTypeRef.voidType(),
                        List.of(params),
                        List.of(subhutiRule),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of(),
                false);
        QinIrClassDeclaration middleParser = new QinIrClassDeclaration(
                "probe",
                "StaticOnlyMiddleParser",
                QinIrTypeRef.classType("probe.StaticOnlyBaseParser"),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "PrimaryExpression",
                        QinIrTypeRef.voidType(),
                        List.of(params),
                        List.of(staticGrammarOnly, subhutiRule),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
                List.of(),
                false);
        QinIrClassDeclaration childParser = new QinIrClassDeclaration(
                "probe",
                "StaticOnlyChildParser",
                QinIrTypeRef.classType("probe.StaticOnlyMiddleParser"),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "PrimaryExpression",
                        QinIrTypeRef.voidType(),
                        List.of(params),
                        List.of(subhutiRule),
                        null,
                        List.of(new QinIrStatementExpression(new QinIrInstanceMethodCallExpression(
                                new QinIrIdentifierReference("super"),
                                "PrimaryExpression",
                                List.of(new QinIrIdentifierReference("params"))))),
                        List.of(),
                        null,
                        false)),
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
                List.of(baseParser, middleParser, childParser));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(
                ts.contains("super.__qin_subhuti_raw_PrimaryExpression(params);"),
                "direct static-grammar-only superclass rule should win over inherited overload bridge");
        require(
                !ts.contains("super.__qin_subhuti_raw___qin_overload_PrimaryExpression_1_0(params);"),
                "static-grammar-only superclass rule must not be bypassed by inherited overload bridge");
    }

    private static void assertSubhutiWrapperUsesStaticInlineFunctional(QinIrAnnotation subhutiRule) {
        QinIrClassDeclaration parser = new QinIrClassDeclaration(
                "probe",
                "StaticWrapperParser",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "IncompleteMemberAccessProperty",
                        QinIrTypeRef.voidType(),
                        List.of(),
                        List.of(subhutiRule),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)),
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
                List.of(parser));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(
                ts.contains("return this.executeRuleWrapper(__qin_java_functional(() => {"),
                "Subhuti wrapper should inline the closure-free functional body");
        require(
                ts.contains("return probe_StaticWrapperParser.prototype"
                        + ".__qin_subhuti_raw_IncompleteMemberAccessProperty.call(this);"),
                "Subhuti wrapper should bind to its declaring class raw body");
        require(
                !ts.contains("return this.__qin_subhuti_raw_IncompleteMemberAccessProperty();"),
                "Subhuti wrapper must not dynamically redispatch to a subclass raw body");
        require(
                !ts.contains("const __qin_rule_body = () =>"),
                "Subhuti wrapper must not create a local dynamic function value");
        require(
                !ts.contains("__qin_rule_body.__qinSubhutiRuleName"),
                "Subhuti wrapper must not assign dynamic function metadata");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
