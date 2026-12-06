package com.qin.lang.pipeline.cfa;

import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;
import java.util.List;
import java.util.Map;

public final class QinCfaObjectLiteralParameterSmokeTestMain {
    private QinCfaObjectLiteralParameterSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinCfaProgram.ObjectLiteral options = new QinCfaProgram.ObjectLiteral(List.of(
                new QinCfaProgram.ObjectProperty("dts", new QinCfaProgram.BooleanLiteral(false))));
        QinCfaProgram program = new QinCfaProgram(
                List.of(),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "QinCfaObjectLiteralParameterSmokeTestMain",
                        QinCfaObjectLiteralParameterSmokeTestMain.class.getName(),
                        "readDts",
                        List.of(options)))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaObjectLiteralParameterSmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName);
        Class<?> generatedClass = new Loader(QinCfaObjectLiteralParameterSmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!"dts=false".equals(result)) {
            throw new AssertionError("expected static object literal parameter result, got " + result);
        }
        System.out.println("QinCfaObjectLiteralParameterSmokeTestMain OK");
    }

    public static String readDts(Map<?, ?> options) {
        return "dts=" + options.get("dts");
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
