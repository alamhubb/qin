package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java generic Set fields and signatures keep element types in emitted TS.
 */
public final class QinJsBackendJavaGenericSetTypeSmokeTestMain {
    private QinJsBackendJavaGenericSetTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrTypeRef keyType = QinIrTypeRef.classType("demo.StaticGrammar$RuleVariantKey");
        QinIrTypeRef setType = QinIrTypeRef.classType("java.util.Set", List.of(keyType));
        QinIrTypeRef iterableIntegerType = QinIrTypeRef.classType(
                "java.lang.Iterable",
                List.of(QinIrTypeRef.classType("java.lang.Integer")));
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                "demo",
                "StaticGrammar",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrFieldDeclaration(
                        "externalVariants",
                        setType,
                        List.<QinIrAnnotation>of(),
                        null)),
                List.of(
                        new QinIrMethodDeclaration(
                                "externalVariants",
                                setType,
                                List.of(),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("externalVariants")),
                        new QinIrMethodDeclaration(
                                "replaceExternalVariants",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter("externalVariants", setType, List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("externalVariants")),
                        new QinIrMethodDeclaration(
                                "scanCandidates",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter("candidates", iterableIntegerType, List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrIdentifierReference("candidates"))),
                List.of(),
                false,
                false);
        QinIrClassDeclaration key = new QinIrClassDeclaration(
                "demo",
                "StaticGrammar$RuleVariantKey",
                null,
                List.of(),
                List.of(),
                List.of(),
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
                List.of(owner, key));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        String setTsType = "__QinJavaUtilSet<demo_StaticGrammar$RuleVariantKey>";
        require(ts.contains("__qin_field_externalVariants: " + setTsType + " | null = null as any;"),
                "externalVariants field TS type");
        require(ts.contains("externalVariants(): " + setTsType + " {"),
                "externalVariants() TS return type");
        require(ts.contains("replaceExternalVariants(externalVariants: " + setTsType + "): void {"),
                "replaceExternalVariants TS parameter type");
        require(ts.contains("scanCandidates(candidates: Iterable<number | null>): void {"),
                "scanCandidates Iterable<T> TS parameter type");
        require(!ts.contains("__qin_field_externalVariants: any"), "no dynamic externalVariants field type");
        require(!ts.contains("scanCandidates(candidates: any)"), "no dynamic Iterable<T> parameter type");

        System.out.println("QinJsBackendJavaGenericSetTypeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
