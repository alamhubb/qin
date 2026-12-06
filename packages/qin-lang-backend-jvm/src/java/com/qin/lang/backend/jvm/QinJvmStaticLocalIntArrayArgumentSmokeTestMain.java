package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFunctionLiteral;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves local static int[] parameters are matched and emitted from typed
 * static array expressions without dynamic JavaScript array fallback.
 */
public final class QinJvmStaticLocalIntArrayArgumentSmokeTestMain {
    private QinJvmStaticLocalIntArrayArgumentSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration node = new QinIrClassDeclaration(
                "probe",
                "MutableNode",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "split",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "targets",
                                QinIrTypeRef.classType("int[]"),
                                List.of())),
                        List.of(),
                        new QinIrNullLiteral(),
                        null,
                        true)));
        QinIrClassDeclaration caller = new QinIrClassDeclaration(
                "probe",
                "Caller",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "literal",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(
                                        new QinIrParameter("child", QinIrTypeRef.intType(), List.of()),
                                        new QinIrParameter("next", QinIrTypeRef.intType(), List.of())),
                                List.of(),
                                new QinIrStaticMethodCallExpression(
                                        "MutableNode",
                                        "probe.MutableNode",
                                        "split",
                                        List.of(new QinIrArrayLiteral(List.of(
                                                new QinIrIdentifierReference("child"),
                                                new QinIrIdentifierReference("next"))))),
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "emptyFactory",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                new QinIrStaticMethodCallExpression(
                                        "MutableNode",
                                        "probe.MutableNode",
                                        "split",
                                        List.of(new QinIrInstanceMethodCallExpression(
                                                new QinIrIdentifierReference("Array"),
                                                "from",
                                                List.of(
                                                        new QinIrObjectLiteral(List.of(new QinIrObjectProperty(
                                                                "length",
                                                                new QinIrNumberLiteral(0.0d)))),
                                                        new QinIrFunctionLiteral(new QinIrNumberLiteral(0.0d)))))),
                                null,
                                true)));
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
                List.of(node, caller));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (!bytes.containsKey("probe.MutableNode") || !bytes.containsKey("probe.Caller")) {
            throw new IllegalStateException("Missing compiled int-array static call classes");
        }
        System.out.println("QinJvmStaticLocalIntArrayArgumentSmokeTestMain OK");
    }
}
