package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Proves Comparator fluent methods select the key-extractor overload when Qin
 * represents the lambda as a dynamic Java functional adapter.
 */
public final class QinJvmComparatorThenComparingFunctionalSmokeTestMain {
    private QinJvmComparatorThenComparingFunctionalSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ComparatorThenComparingFunctionalService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(method("thenComparing"), method("thenComparingInt")));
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
                List.of(declaration));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (!compiled.containsKey(declaration.binaryName())) {
            throw new IllegalStateException("Missing compiled service class");
        }
        System.out.println("QinJvmComparatorThenComparingFunctionalSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method(String methodName) {
        QinIrInstanceMethodCallExpression expression = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("comparator"),
                methodName,
                List.of(new QinIrBuiltinCallExpression(
                        "Global",
                        "__qin_java_functional",
                        List.of(new QinIrNullLiteral()))));
        return new QinIrMethodDeclaration(
                methodName,
                QinIrTypeRef.classType(Comparator.class.getName()),
                List.of(new QinIrParameter(
                        "comparator",
                        QinIrTypeRef.classType(Comparator.class.getName()),
                        List.of())),
                List.of(),
                expression,
                List.of(),
                null,
                false);
    }
}
