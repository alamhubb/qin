package com.qin.lang.pipeline.cfa;

import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;
import com.slime.ast.SourceLocation;
import com.subhuti.struct.SubhutiSourceLocation;
import java.util.List;

public final class QinCfaStaticNullOverloadSmokeTestMain {
    private QinCfaStaticNullOverloadSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinCfaProgram program = new QinCfaProgram(
                List.of(),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "QinCfaStaticNullOverloadSmokeTestMain",
                        QinCfaStaticNullOverloadSmokeTestMain.class.getName(),
                        "wrap",
                        List.of(
                                new QinCfaProgram.StaticMethodCallExpression(
                                        "QinCfaStaticNullOverloadSmokeTestMain",
                                        QinCfaStaticNullOverloadSmokeTestMain.class.getName(),
                                        "makeNode",
                                        List.of(new QinCfaProgram.StringLiteral("value"),
                                                new QinCfaProgram.NullLiteral())),
                                new QinCfaProgram.ArrayLiteral(List.of()))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaStaticNullOverloadSmokeGenerated";
        byte[] bytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName);
        Class<?> generatedClass = new Loader(QinCfaStaticNullOverloadSmokeTestMain.class.getClassLoader())
                .define(generatedName, bytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!"source:0".equals(result)) {
            throw new AssertionError("expected source-order overload with empty typed array, got " + result);
        }
        System.out.println("QinCfaStaticNullOverloadSmokeTestMain OK");
    }

    public static Leaf makeNode(String value, SourceLocation location) {
        return new Leaf("source");
    }

    public static Leaf makeNode(String value, SubhutiSourceLocation location) {
        return new Leaf("subhuti");
    }

    public static String wrap(Node node, Node[] children) {
        return ((Leaf) node).kind + ":" + children.length;
    }

    public interface Node {
    }

    public static final class Leaf implements Node {
        private final String kind;

        private Leaf(String kind) {
            this.kind = kind;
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
