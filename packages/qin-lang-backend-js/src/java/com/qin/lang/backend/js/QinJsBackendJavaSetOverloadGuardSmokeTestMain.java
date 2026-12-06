package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves java.util.Set overload guards use the Java SDK alias instanceof helper.
 */
public final class QinJsBackendJavaSetOverloadGuardSmokeTestMain {
    private QinJsBackendJavaSetOverloadGuardSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrTypeRef stringSetType = QinIrTypeRef.classType(
                "java.util.Set",
                List.of(QinIrTypeRef.stringType()));
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                "demo",
                "SetConstructorProbe",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter("values", stringSetType, List.<QinIrAnnotation>of())),
                        List.<QinIrAnnotation>of(),
                        new QinIrIdentifierReference("values"))),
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
                List.of(owner));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(ts.contains("constructor(...__qin_args: any[])"), "constructor dispatcher");
        require(ts.contains("__qin_instanceof__(__qin_args[0], __QinJavaUtilHashSet)"),
                "HashSet Set guard uses alias helper");
        require(ts.contains("__qin_instanceof__(__qin_args[0], __QinJavaUtilTreeSet)"),
                "TreeSet Set guard uses alias helper");
        require(ts.contains("__qin_instanceof__(__qin_args[0], __QinJavaUtilUnmodifiableSet)"),
                "unmodifiable/native Set guard uses alias helper");
        require(!ts.contains("__qin_args[0] instanceof __QinJavaUtilHashSet"),
                "no raw HashSet instanceof in Set overload guard");
        require(!ts.contains("__qin_args[0] instanceof __QinJavaUtilUnmodifiableSet"),
                "no raw unmodifiable Set instanceof in Set overload guard");

        System.out.println("QinJsBackendJavaSetOverloadGuardSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
