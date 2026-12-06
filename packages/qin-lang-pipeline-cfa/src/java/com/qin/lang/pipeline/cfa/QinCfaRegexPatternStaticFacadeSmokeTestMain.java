package com.qin.lang.pipeline.cfa;

import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;
import java.util.List;
import java.util.regex.Pattern;

public final class QinCfaRegexPatternStaticFacadeSmokeTestMain {
    private QinCfaRegexPatternStaticFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinCfaProgram program = new QinCfaProgram(
                List.of(),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "__QinJavaUtilRegexPattern",
                        "__QinJavaUtilRegexPattern",
                        "compile",
                        List.of(new QinCfaProgram.StringLiteral("a+"))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaRegexPatternStaticFacadeSmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName);
        Class<?> generatedClass = new Loader(QinCfaRegexPatternStaticFacadeSmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!(result instanceof Pattern pattern) || !pattern.matcher("aaa").matches()) {
            throw new AssertionError("expected java.util.regex.Pattern result, got " + result);
        }
        System.out.println("QinCfaRegexPatternStaticFacadeSmokeTestMain OK");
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
