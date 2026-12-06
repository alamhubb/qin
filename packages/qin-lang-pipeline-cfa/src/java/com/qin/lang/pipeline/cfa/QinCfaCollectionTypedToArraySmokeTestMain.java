package com.qin.lang.pipeline.cfa;

import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;

import java.util.List;

public final class QinCfaCollectionTypedToArraySmokeTestMain {
    private QinCfaCollectionTypedToArraySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinCfaProgram.Expression typedArraySeed = new QinCfaProgram.BuiltinCallExpression(
                "Array",
                "from",
                List.of(
                        new QinCfaProgram.ObjectLiteral(List.of(new QinCfaProgram.ObjectProperty(
                                "length",
                                new QinCfaProgram.NumberLiteral(0)))),
                        new QinCfaProgram.FunctionLiteral(new QinCfaProgram.NullLiteral())));
        QinCfaProgram program = new QinCfaProgram(
                List.of(new QinCfaProgram.ConstDeclaration(
                        "items",
                        new QinCfaProgram.JavaNewExpression(
                                "ArrayList",
                                "java.util.ArrayList",
                                List.of()))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        new QinCfaProgram.JavaInstanceMethodCall(
                                "items",
                                "java.util.ArrayList",
                                "add",
                                List.of(new QinCfaProgram.StringLiteral("a"))),
                        new QinCfaProgram.JavaInstanceMethodCall(
                                "items",
                                "java.util.ArrayList",
                                "toArray",
                                List.of(typedArraySeed))),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaCollectionTypedToArraySmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName);
        Class<?> generatedClass = new Loader(QinCfaCollectionTypedToArraySmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        generatedClass.getMethod("run").invoke(null);
        System.out.println("QinCfaCollectionTypedToArraySmokeTestMain OK");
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
