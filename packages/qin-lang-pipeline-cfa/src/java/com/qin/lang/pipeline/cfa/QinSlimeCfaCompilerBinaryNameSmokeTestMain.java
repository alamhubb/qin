package com.qin.lang.pipeline.cfa;

import java.lang.reflect.Method;

public final class QinSlimeCfaCompilerBinaryNameSmokeTestMain {
    private QinSlimeCfaCompilerBinaryNameSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Method canonicalMethod = QinSlimeCfaCompiler.class.getDeclaredMethod(
                "canonicalDeclarationClassBinaryName",
                String.class);
        canonicalMethod.setAccessible(true);

        QinSlimeCfaCompiler compiler = new QinSlimeCfaCompiler();
        assertEquals(
                "com_slime_parser_class__SlimeClassParser",
                canonicalMethod.invoke(compiler, "com_slime_parser_class__SlimeClassParser"),
                "generated declaration class name must stay flat");
        assertEquals(
                "java.lang.String",
                canonicalMethod.invoke(compiler, "__QinJavaLangString"),
                "jdk alias must still canonicalize");

        System.out.println("QinSlimeCfaCompilerBinaryNameSmokeTestMain OK");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new IllegalStateException(message + ": expected=" + expected + " actual=" + actual);
        }
    }
}
