package com.qin.lang.frontend.adapter;

import java.lang.reflect.Method;

public final class QinDeclarationIrLowererBinaryNameSmokeTestMain {
    private QinDeclarationIrLowererBinaryNameSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Method canonicalMethod = QinDeclarationIrLowerer.class.getDeclaredMethod(
                "canonicalDeclarationBinaryName",
                String.class);
        canonicalMethod.setAccessible(true);

        assertEquals(
                "com_slime_parser_class__SlimeClassParser",
                canonicalMethod.invoke(null, "com_slime_parser_class__SlimeClassParser"),
                "generated declaration class name must stay flat");
        assertEquals(
                "java.lang.String",
                canonicalMethod.invoke(null, "__QinJavaLangString"),
                "jdk alias must still canonicalize");

        System.out.println("QinDeclarationIrLowererBinaryNameSmokeTestMain OK");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new IllegalStateException(message + ": expected=" + expected + " actual=" + actual);
        }
    }
}
