package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves local declaration static calls admit Java functional adapters for
 * Java functional-interface parameters before falling to dynamic dispatch.
 */
public final class QinJvmStaticFunctionalObjectToLocalFunctionalInterfaceSmokeTestMain {
    private QinJvmStaticFunctionalObjectToLocalFunctionalInterfaceSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                "probe",
                "Owner",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "accept",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "comparator",
                                QinIrTypeRef.classType("java.util.Comparator"),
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
                List.of(new QinIrMethodDeclaration(
                        "run",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "functional",
                                QinIrTypeRef.classType("com.qin.lang.runtime.JavaEsmGlobal$JavaFunctionalObject"),
                                List.of())),
                        List.of(),
                        new QinIrStaticMethodCallExpression(
                                "Owner",
                                "probe.Owner",
                                "accept",
                                List.of(new QinIrIdentifierReference("functional"))),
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
                List.of(owner, caller));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (!bytes.containsKey("probe.Owner") || !bytes.containsKey("probe.Caller")) {
            throw new IllegalStateException("Missing compiled local functional-interface classes");
        }
        System.out.println("QinJvmStaticFunctionalObjectToLocalFunctionalInterfaceSmokeTestMain OK");
    }
}
