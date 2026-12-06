package com.qin.lang.frontend.adapter;

import java.lang.reflect.Method;

public final class QinTopLevelIrAssemblerBinaryNameSmokeTestMain {
    private QinTopLevelIrAssemblerBinaryNameSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Method canonicalMethod = QinTopLevelIrAssembler.class.getDeclaredMethod(
                "canonicalDeclarationBinaryName",
                String.class);
        canonicalMethod.setAccessible(true);
        Method inferredMethod = QinTopLevelIrAssembler.class.getDeclaredMethod(
                "inferredOriginalJavaBinaryName",
                String.class);
        inferredMethod.setAccessible(true);

        QinTopLevelIrAssembler assembler = new QinTopLevelIrAssembler(null);

        assertEquals(
                "com_slime_parser_class__SlimeClassParser",
                canonicalMethod.invoke(null, "com_slime_parser_class__SlimeClassParser"),
                "generated declaration class name must stay flat");
        assertEquals(
                "java.lang.String",
                canonicalMethod.invoke(null, "__QinJavaLangString"),
                "jdk alias must still canonicalize");
        assertEquals(
                null,
                inferredMethod.invoke(assembler, "com_slime_parser_class__SlimeClassParser"),
                "flat generated declaration name must not be re-dotted");

        System.out.println("QinTopLevelIrAssemblerBinaryNameSmokeTestMain OK");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new IllegalStateException(message + ": expected=" + expected + " actual=" + actual);
        }
    }
}
