package com.qin.lang.pipeline.cfa;

import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;
import java.util.List;

public final class QinCfaFixedAritySpreadStaticCallSmokeTestMain {
    private QinCfaFixedAritySpreadStaticCallSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinCfaProgram program = new QinCfaProgram(
                List.of(),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "Integer",
                        Integer.class.getName(),
                        "sum",
                        List.of(new QinCfaProgram.SpreadArgumentExpression(new QinCfaProgram.ArrayLiteral(List.of(
                                new QinCfaProgram.NumberLiteral(20.0),
                                new QinCfaProgram.NumberLiteral(22.0)))))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaFixedAritySpreadStaticCallSmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName);
        Class<?> generatedClass = new Loader(QinCfaFixedAritySpreadStaticCallSmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!(result instanceof Integer value) || value != 42) {
            throw new AssertionError("expected static Integer.sum spread result 42, got " + result);
        }
        System.out.println("QinCfaFixedAritySpreadStaticCallSmokeTestMain OK");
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
