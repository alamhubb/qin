package com.qin.lang.pipeline.cfa;

import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;
import java.util.List;
import java.util.Set;

public final class QinCfaJdkCollectionVarArgsSmokeTestMain {
    private QinCfaJdkCollectionVarArgsSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinCfaProgram.Expression> values = List.of(
                new QinCfaProgram.StringLiteral("break"),
                new QinCfaProgram.StringLiteral("case"),
                new QinCfaProgram.StringLiteral("catch"),
                new QinCfaProgram.StringLiteral("class"),
                new QinCfaProgram.StringLiteral("const"),
                new QinCfaProgram.StringLiteral("continue"),
                new QinCfaProgram.StringLiteral("debugger"),
                new QinCfaProgram.StringLiteral("default"),
                new QinCfaProgram.StringLiteral("delete"),
                new QinCfaProgram.StringLiteral("do"),
                new QinCfaProgram.StringLiteral("else"));
        QinCfaProgram program = new QinCfaProgram(
                List.of(),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "__QinJavaUtilSet",
                        "__QinJavaUtilSet",
                        "of",
                        values))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaJdkCollectionVarArgsSmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName);
        Class<?> generatedClass = new Loader(QinCfaJdkCollectionVarArgsSmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!(result instanceof Set<?> set) || !set.contains("class") || set.size() != values.size()) {
            throw new AssertionError("expected Set.of varargs result, got " + result);
        }
        System.out.println("QinCfaJdkCollectionVarArgsSmokeTestMain OK");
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
