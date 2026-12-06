package com.qin.lang.pipeline.cfa;

import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;
import java.util.List;

public final class QinCfaComparatorFunctionalInterfaceSmokeTestMain {
    private QinCfaComparatorFunctionalInterfaceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        assertComparator(
                "direct function literal",
                new QinCfaProgram.FunctionLiteral(new QinCfaProgram.NumberLiteral(1)));
        assertComparator(
                "generated __qin_java_functional helper call",
                generatedJavaFunctionalCall(new QinCfaProgram.NumberLiteral(1)));
        System.out.println("QinCfaComparatorFunctionalInterfaceSmokeTestMain OK");
    }

    private static QinCfaProgram.Expression generatedJavaFunctionalCall(QinCfaProgram.Expression bodyValue) {
        QinCfaProgram.ObjectLiteral literalBody = new QinCfaProgram.ObjectLiteral(List.of(
                new QinCfaProgram.ObjectProperty("type", new QinCfaProgram.StringLiteral("Literal")),
                new QinCfaProgram.ObjectProperty("value", bodyValue)));
        QinCfaProgram.ObjectLiteral arrowAst = new QinCfaProgram.ObjectLiteral(List.of(
                new QinCfaProgram.ObjectProperty(
                        "type",
                        new QinCfaProgram.StringLiteral("ArrowFunctionExpression")),
                new QinCfaProgram.ObjectProperty("expression", new QinCfaProgram.BooleanLiteral(true)),
                new QinCfaProgram.ObjectProperty("body", literalBody)));
        QinCfaProgram.ObjectLiteral functionDefinition = new QinCfaProgram.ObjectLiteral(List.of(
                new QinCfaProgram.ObjectProperty(
                        "__qin_function_value_shape",
                        new QinCfaProgram.StringLiteral("value")),
                new QinCfaProgram.ObjectProperty("ast", arrowAst)));
        QinCfaProgram.BuiltinCallExpression makeFunction = new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_make_function__",
                List.of(functionDefinition));
        return new QinCfaProgram.BuiltinCallExpression(
                "Global",
                "__qin_call__",
                List.of(
                        new QinCfaProgram.BuiltinCallExpression(
                                "Global",
                                "__qin_global__",
                                List.of(new QinCfaProgram.StringLiteral("__qin_java_functional"))),
                        makeFunction));
    }

    private static void assertComparator(String label, QinCfaProgram.Expression functionArgument) throws Exception {
        QinCfaProgram program = new QinCfaProgram(
                List.of(),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "Comparator",
                        "java.util.Comparator",
                        "comparing",
                        List.of(functionArgument)))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaComparatorFunctionalInterfaceSmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName);
        Class<?> generatedClass = new Loader(QinCfaComparatorFunctionalInterfaceSmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!(result instanceof java.util.Comparator<?>)) {
            throw new AssertionError(label + ": expected Comparator result, got " + result);
        }
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
