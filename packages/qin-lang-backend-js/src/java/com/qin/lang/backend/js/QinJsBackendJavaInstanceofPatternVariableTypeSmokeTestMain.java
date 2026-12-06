package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrIfStatement;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaInstanceofPatternExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrTypeRef;
import java.util.List;
import java.util.Set;

/**
 * Proves Java instanceof pattern locals keep their static target type in emitted TS.
 */
public final class QinJsBackendJavaInstanceofPatternVariableTypeSmokeTestMain {
    private QinJsBackendJavaInstanceofPatternVariableTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String binaryName = "probe.PatternTarget";
        QinIrClassDeclaration target = new QinIrClassDeclaration(
                "probe",
                "PatternTarget",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "accepts",
                        QinIrTypeRef.booleanType(),
                        List.of(new QinIrParameter(
                                "other",
                                QinIrTypeRef.classType(Object.class.getName()),
                                List.<QinIrAnnotation>of())),
                        List.<QinIrAnnotation>of(),
                        new QinIrJavaInstanceofPatternExpression(
                                new QinIrIdentifierReference("other"),
                                "PatternTarget",
                                binaryName,
                                "that")),
                numberPatternMethod()),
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
                List.of(target));

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());

        require(ts.contains("let that: probe_PatternTarget = null as any;"),
                "instanceof pattern local should use target class type");
        require(!ts.contains("let that: any = null;"),
                "instanceof pattern local must not erase the Java target type to any");
        require(!ts.contains("const __qin_pattern_value"),
                "side-effect-free instanceof pattern values should not lower through closure temp state");
        require(ts.contains("that = other, true"),
                "instanceof pattern local assignment should stay visible in the static expression path");
        require(ts.contains("let number: __QinJavaLangNumber = null as any;"),
                "Java Number pattern locals should preserve Java object facade type");
        require(ts.contains("__QinJavaLangNumber.doubleValue(number)"),
                "Java Number pattern receiver calls should lower through the static helper facade");
        System.out.println("QinJsBackendJavaInstanceofPatternVariableTypeSmokeTestMain passed.");
    }

    private static QinIrMethodDeclaration numberPatternMethod() {
        QinIrJavaInstanceofPatternExpression test = new QinIrJavaInstanceofPatternExpression(
                new QinIrIdentifierReference("value"),
                "Number",
                "java.lang.Number",
                "number");
        QinIrInstanceMethodCallExpression doubleValue = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("number"),
                "java.lang.Number",
                "doubleValue",
                List.of());
        return new QinIrMethodDeclaration(
                "numberValue",
                QinIrTypeRef.doubleType(),
                List.of(new QinIrParameter(
                        "value",
                        QinIrTypeRef.classType(Object.class.getName()),
                        List.<QinIrAnnotation>of())),
                List.<QinIrAnnotation>of(),
                null,
                List.of(new QinIrIfStatement(
                        test,
                        List.of(new QinIrReturnStatement(doubleValue)),
                        List.of(new QinIrReturnStatement(new QinIrNumberLiteral(-1))))),
                List.of(),
                null,
                false);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
