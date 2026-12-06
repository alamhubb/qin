package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrIfStatement;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaInstanceofPatternExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java instanceof pattern variables with the same source name stay typed per branch.
 */
public final class QinJsBackendJavaPatternVariableShadowSmokeTestMain {
    private QinJsBackendJavaPatternVariableShadowSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrTypeRef stringType = QinIrTypeRef.stringType();
        QinIrTypeRef objectType = QinIrTypeRef.classType("java.lang.Object");
        QinIrTypeRef classType = QinIrTypeRef.classType("java.lang.Class");
        QinIrTypeRef nestedStringListType = QinIrTypeRef.classType(
                "java.util.List",
                List.of(QinIrTypeRef.classType("java.util.List", List.of(stringType))));
        QinIrTypeRef supplierArrayType = QinIrTypeRef.classType("[Ljava.util.function.Supplier;");
        QinIrClassDeclaration left = patternClass("LeftDefinition", "left");
        QinIrClassDeclaration right = patternClass("RightDefinition", "right");
        QinIrClassDeclaration probe = new QinIrClassDeclaration(
                "probe",
                "PatternShadowProbe",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "compiledLookaheadDefinition",
                        stringType,
                        List.of(new QinIrParameter("definition", objectType, List.of())),
                        List.<QinIrAnnotation>of(),
                        null,
                        List.of(
                                patternIf("definition", "LeftDefinition"),
                                patternIf("definition", "RightDefinition"),
                                new QinIrReturnStatement(new QinIrStringLiteral("none"))),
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
                List.of(
                        left,
                        right,
                        probe,
                        classParamProbe(classType),
                        overloadListProbe(nestedStringListType),
                        functionalVarargsProbe(supplierArrayType)));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(ts.contains("let same: any = null;"), "outer shared pattern temp remains explicit");
        require(ts.contains("let same: probe_LeftDefinition = __qin_pattern_same as any;"),
                "left branch typed pattern shadow");
        require(ts.contains("let same: probe_RightDefinition = __qin_pattern_same as any;"),
                "right branch typed pattern shadow");
        require(ts.contains("accept(clazz: __QinJavaLangClass): string {"),
                "java.lang.Class parameter TS type");
        require(!ts.contains("__qin_list_item"), "no nested overload list arrow adaptation");
        require(ts.contains("for (const __qin_arg of rules)"),
                "functional varargs normalization uses static loop");
        require(ts.contains("const __qin_functional_rules_0: __QinJavaUtilArrayList<QinJavaSupplier> = new __QinJavaUtilArrayList();"),
                "functional varargs normalization preserves alias element type");
        require(ts.contains("__qin_functional_rules_0.add(__qin_java_functional(__qin_arg));"),
                "functional varargs normalization uses static Java list add");
        require(!ts.contains(".map((__qin_arg) => __qin_java_functional(__qin_arg))"),
                "no dynamic arrow map for functional varargs normalization");

        System.out.println("QinJsBackendJavaPatternVariableShadowSmokeTestMain OK");
    }

    private static QinIrClassDeclaration patternClass(String name, String result) {
        return new QinIrClassDeclaration(
                "probe",
                name,
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "lexerMode",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.<QinIrAnnotation>of(),
                        new QinIrStringLiteral(result))),
                List.of(),
                false,
                false);
    }

    private static QinIrClassDeclaration classParamProbe(QinIrTypeRef classType) {
        return new QinIrClassDeclaration(
                "probe",
                "ClassParamProbe",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "accept",
                        QinIrTypeRef.stringType(),
                        List.of(new QinIrParameter("clazz", classType, List.of())),
                        List.<QinIrAnnotation>of(),
                        new QinIrStringLiteral("ok"))),
                List.of(),
                false,
                false);
    }

    private static QinIrClassDeclaration overloadListProbe(QinIrTypeRef nestedStringListType) {
        return new QinIrClassDeclaration(
                "probe",
                "OverloadListProbe",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "accept",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter("items", nestedStringListType, List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrStringLiteral("nested")),
                        new QinIrMethodDeclaration(
                                "accept",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter("items", QinIrTypeRef.classType("java.util.List"), List.of()),
                                        new QinIrParameter("count", QinIrTypeRef.intType(), List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrStringLiteral("count"))),
                List.of(),
                false,
                false);
    }

    private static QinIrClassDeclaration functionalVarargsProbe(QinIrTypeRef supplierArrayType) {
        return new QinIrClassDeclaration(
                "probe",
                "FunctionalVarargsProbe",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "sequence",
                        QinIrTypeRef.stringType(),
                        List.of(new QinIrParameter("rules", supplierArrayType, List.of(), true)),
                        List.<QinIrAnnotation>of(),
                        new QinIrStringLiteral("ok"))),
                List.of(),
                false,
                false);
    }

    private static QinIrIfStatement patternIf(String sourceName, String className) {
        String owner = "probe." + className;
        return new QinIrIfStatement(
                new QinIrJavaInstanceofPatternExpression(
                        new QinIrIdentifierReference(sourceName),
                        className,
                        owner,
                        "same"),
                List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("same"),
                        owner,
                        "lexerMode",
                        List.of()))),
                List.of());
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
