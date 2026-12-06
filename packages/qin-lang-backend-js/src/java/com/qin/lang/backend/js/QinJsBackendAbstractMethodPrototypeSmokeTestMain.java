package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves abstract Java declarations do not materialize as JS prototype throw methods.
 */
public final class QinJsBackendAbstractMethodPrototypeSmokeTestMain {
    private QinJsBackendAbstractMethodPrototypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        assertPureAbstractMethodDoesNotMaterializeThrowingPrototype();
        assertMixedAbstractOverloadKeepsDispatcherSlot();
        System.out.println("QinJsBackendAbstractMethodPrototypeSmokeTestMain OK");
    }

    private static void assertPureAbstractMethodDoesNotMaterializeThrowingPrototype() {
        QinIrClassDeclaration base = new QinIrClassDeclaration(
                "probe",
                "Base",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "body",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.<QinIrAnnotation>of(),
                        new QinIrStringLiteral("ok"))),
                List.of(),
                false,
                false);
        QinIrClassDeclaration mid = new QinIrClassDeclaration(
                "probe",
                "Mid",
                QinIrTypeRef.classType("probe.Base"),
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "body",
                        QinIrTypeRef.stringType(),
                        List.of(),
                        List.<QinIrAnnotation>of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false,
                        true)),
                List.of(),
                false,
                false);
        QinIrClassDeclaration child = new QinIrClassDeclaration(
                "probe",
                "Child",
                QinIrTypeRef.classType("probe.Mid"),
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
                List.of(base, mid, child));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());

        require(ts.contains("class probe_Base"), "base class should be emitted");
        require(ts.contains("body()"), "concrete base method should be emitted");
        require(ts.contains("class probe_Mid extends probe_Base"), "mid class should extend base");
        require(!ts.contains("Abstract Java method is not implemented: body"),
                "abstract declarations must not become prototype throw methods");
        require(ts.contains("class probe_Child extends probe_Mid"), "child class should extend mid");
    }

    private static void assertMixedAbstractOverloadKeepsDispatcherSlot() {
        QinIrParameter params = new QinIrParameter(
                "params",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of());
        QinIrClassDeclaration parser = new QinIrClassDeclaration(
                "probe",
                "MixedAbstractOverloadParser",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "Expression",
                                QinIrTypeRef.voidType(),
                                List.of(params),
                                List.of(),
                                null,
                                List.of(),
                                List.of(),
                                null,
                                false,
                                true),
                        new QinIrMethodDeclaration(
                                "Expression",
                                QinIrTypeRef.voidType(),
                                List.of(),
                                List.of(),
                                null,
                                List.of(),
                                List.of(),
                                null,
                                false,
                                false)),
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
                List.of(parser));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());

        require(ts.contains("Expression(...__qin_args"),
                "mixed abstract/concrete overloads should keep a public dispatcher");
        require(ts.contains("__qin_overload_Expression_1_0(__qin_args[0])"),
                "abstract overload arity should stay visible to static callers");
        require(ts.contains("Abstract Java method is not implemented: Expression"),
                "abstract overload implementation slot should fail only if executed directly");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
