package com.qin.lang.backend.js;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Set;

/**
 * Proves Java method return types are preserved in generated TypeScript.
 */
public final class QinJsBackendJavaMethodReturnTypeSmokeTestMain {
    private QinJsBackendJavaMethodReturnTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                "probe",
                "MethodReturnTypes",
                null,
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "hasFlag",
                                QinIrTypeRef.booleanType(),
                                List.of(),
                                List.of(),
                                new QinIrBooleanLiteral(true)),
                        new QinIrMethodDeclaration(
                                "name",
                                QinIrTypeRef.stringType(),
                                List.of(),
                                List.of(),
                                new QinIrStringLiteral("qin")),
                        new QinIrMethodDeclaration(
                                "count",
                                QinIrTypeRef.doubleType(),
                                List.of(),
                                List.of(),
                                new QinIrNumberLiteral(3)),
                        new QinIrMethodDeclaration(
                                "selfOrNull",
                                QinIrTypeRef.classType("probe.MethodReturnTypes"),
                                List.of(),
                                List.of(),
                                new QinIrNullLiteral()),
                        new QinIrMethodDeclaration(
                                "nothing",
                                QinIrTypeRef.voidType(),
                                List.of(),
                                List.of(),
                                new QinIrNullLiteral()),
                        new QinIrMethodDeclaration(
                                "regexSource",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter(
                                        "pattern",
                                        QinIrTypeRef.classType("java.util.regex.Pattern"),
                                        List.of())),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("pattern"),
                                        "pattern",
                                        List.of())),
                        new QinIrMethodDeclaration(
                                "builderText",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter(
                                        "builder",
                                        QinIrTypeRef.classType("java.lang.StringBuilder"),
                                        List.of())),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("builder"),
                                        "toString",
                                        List.of())),
                        new QinIrMethodDeclaration(
                                "unsupportedMessage",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter(
                                        "error",
                                        QinIrTypeRef.classType("java.lang.UnsupportedOperationException"),
                                        List.of())),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("error"),
                                        "getMessage",
                                        List.of())),
                        new QinIrMethodDeclaration(
                                "reflectMethod",
                                QinIrTypeRef.classType("java.lang.reflect.Method"),
                                List.of(),
                                List.of(),
                                new QinIrNullLiteral()),
                        new QinIrMethodDeclaration(
                                "touchReflectMethod",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter(
                                        "method",
                                        QinIrTypeRef.classType("java.lang.reflect.Method"),
                                        List.of())),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("method"),
                                        "setAccessible",
                                        List.of(new QinIrBooleanLiteral(true)))),
                        new QinIrMethodDeclaration(
                                "streamItems",
                                QinIrTypeRef.classType(
                                        "java.util.stream.Stream",
                                        List.of(QinIrTypeRef.stringType())),
                                List.of(),
                                List.of(),
                                new QinIrNullLiteral()),
                        new QinIrMethodDeclaration(
                                "functionValue",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(new QinIrParameter(
                                        "callback",
                                        QinIrTypeRef.classType("java.util.function.Function"),
                                        List.of())),
                                List.of(),
                                new QinIrNullLiteral()),
                        new QinIrMethodDeclaration(
                                "mergeValue",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(new QinIrParameter(
                                        "callback",
                                        QinIrTypeRef.classType("java.util.function.BiFunction"),
                                        List.of())),
                                List.of(),
                                new QinIrNullLiteral()),
                        new QinIrMethodDeclaration(
                                "chain",
                                QinIrTypeRef.classType("probe.MethodReturnTypes"),
                                List.of(new QinIrParameter(
                                        "name",
                                        QinIrTypeRef.stringType(),
                                        List.of())),
                                List.of(),
                                new QinIrThisExpression()),
                        new QinIrMethodDeclaration(
                                "chain",
                                QinIrTypeRef.classType("probe.MethodReturnTypes"),
                                List.of(new QinIrParameter(
                                        "pattern",
                                        QinIrTypeRef.classType("java.util.regex.Pattern"),
                                        List.of())),
                                List.of(),
                                new QinIrThisExpression()),
                        new QinIrMethodDeclaration(
                                "collect",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter(
                                        "scope",
                                        QinIrTypeRef.stringType(),
                                        List.of())),
                                List.of(),
                                new QinIrNullLiteral()),
                        new QinIrMethodDeclaration(
                                "collect",
                                QinIrTypeRef.voidType(),
                                List.of(
                                        new QinIrParameter(
                                                "scope",
                                                QinIrTypeRef.stringType(),
                                                List.of()),
                                        new QinIrParameter(
                                                "names",
                                                QinIrTypeRef.classType("[Ljava.lang.String;"),
                                                List.of(),
                                                true)),
                                List.of(),
                                new QinIrNullLiteral())));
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

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript())
                .compileProgramWithExternalJavaSdk(program, Set.of());
        require(ts.contains("hasFlag(): boolean"), "boolean return");
        require(ts.contains("name(): string"), "string return");
        require(ts.contains("count(): number"), "numeric return");
        require(ts.contains("selfOrNull(): probe_MethodReturnTypes"), "class return");
        require(ts.contains("nothing(): void"), "void return");
        require(ts.contains("regexSource(pattern: __QinJavaUtilRegexPattern): string"), "Java SDK parameter type");
        require(!ts.contains("regexSource(pattern: any)"), "Java SDK parameter must not be any");
        require(ts.contains("builderText(builder: __QinJavaLangStringBuilder): string"), "StringBuilder parameter type");
        require(!ts.contains("builderText(builder: any)"), "StringBuilder parameter must not be any");
        require(ts.contains("unsupportedMessage(error: __QinJavaLangUnsupportedOperationException): string"),
                "UnsupportedOperationException parameter type");
        require(!ts.contains("unsupportedMessage(error: any)"),
                "UnsupportedOperationException parameter must not be any");
        require(ts.contains("reflectMethod(): __QinJavaLangReflectMethod"), "reflect Method return type");
        require(!ts.contains("reflectMethod(): any"), "reflect Method return type must not be any");
        require(ts.contains("touchReflectMethod(method: __QinJavaLangReflectMethod): void"),
                "reflect Method parameter type");
        require(!ts.contains("touchReflectMethod(method: any)"), "reflect Method parameter must not be any");
        require(ts.contains("streamItems(): __QinJavaUtilStream<string>"), "Java Stream return type");
        require(!ts.contains("streamItems(): any"), "Java Stream return type must not be any");
        require(ts.contains("functionValue(callback: QinJavaFunction): any"), "Java Function parameter type");
        require(!ts.contains("functionValue(callback: any): any"), "Java Function parameter must not be any");
        require(ts.contains("mergeValue(callback: QinJavaBiFunction): any"), "Java BiFunction parameter type");
        require(!ts.contains("mergeValue(callback: any): any"), "Java BiFunction parameter must not be any");
        require(ts.contains("chain(...__qin_args: any[]): probe_MethodReturnTypes"), "overload dispatcher return");
        require(!ts.contains("chain(...__qin_args: any[]): any"), "overload dispatcher return must not be any");
        require(ts.contains("for (let __qin_varargs_i_"), "varargs dispatcher loop");
        require(!ts.contains(".every((__qin_arg)"), "varargs dispatcher must not use Array.every callback");
        require(!ts.contains("...__qin_args.slice("), "varargs dispatcher must not spread sliced args");
        require(!ts.contains("hasFlag(): any"), "boolean must not be any");

        System.out.println("QinJsBackendJavaMethodReturnTypeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
