package com.qin.lang.runtime;

/**
 * Proves the JVM JS runtime exposes standard static String constructor methods
 * used by Java SDK shims such as Character.__char().
 */
public final class JavaEsmStringStaticMethodSmokeTestMain {
    private JavaEsmStringStaticMethodSmokeTestMain() {
    }

    public static void main(String[] args) {
        Object ascii = JavaEsmGlobal.__qin_call_method__("String", "fromCodePoint", 99);
        if (!"c".equals(ascii)) {
            throw new IllegalStateException("Unexpected String.fromCodePoint(99): " + ascii);
        }

        Object supplementary = JavaEsmGlobal.__qin_call_method__("String", "fromCodePoint", 0x1F600);
        if (!"\uD83D\uDE00".equals(supplementary)) {
            throw new IllegalStateException("Unexpected String.fromCodePoint(0x1F600): " + supplementary);
        }

        Object fromCharCode = JavaEsmGlobal.__qin_call_method__("String", "fromCharCode", 65, 66);
        if (!"AB".equals(fromCharCode)) {
            throw new IllegalStateException("Unexpected String.fromCharCode(65, 66): " + fromCharCode);
        }

        System.out.println("JavaEsmStringStaticMethodSmokeTestMain passed.");
    }
}
