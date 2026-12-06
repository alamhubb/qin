package com.qin.lang.pipeline.cfa;

import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;
import java.util.List;

public final class QinCfaRestArgumentSpreadSmokeTestMain {
    private QinCfaRestArgumentSpreadSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinCfaProgram program = new QinCfaProgram(
                List.of(),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.BuiltinCallExpression(
                        "Global",
                        "__qin_array_literal__",
                        List.of(
                                new QinCfaProgram.StringLiteral("a"),
                                new QinCfaProgram.SpreadArgumentExpression(new QinCfaProgram.ArrayLiteral(List.of(
                                        new QinCfaProgram.StringLiteral("b"),
                                        new QinCfaProgram.StringLiteral("c")))),
                                new QinCfaProgram.StringLiteral("d"))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaRestArgumentSpreadSmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName);
        Class<?> generatedClass = new Loader(QinCfaRestArgumentSpreadSmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!(result instanceof List<?> values)
                || values.size() != 4
                || !"a".equals(values.get(0))
                || !"b".equals(values.get(1))
                || !"c".equals(values.get(2))
                || !"d".equals(values.get(3))) {
            throw new AssertionError("expected flattened rest spread [a, b, c, d], got " + result);
        }
        System.out.println("QinCfaRestArgumentSpreadSmokeTestMain OK");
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
