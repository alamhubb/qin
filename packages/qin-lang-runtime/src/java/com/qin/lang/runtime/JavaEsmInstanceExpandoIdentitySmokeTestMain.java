package com.qin.lang.runtime;

/**
 * Proves JS expando storage is keyed by object identity and never invokes
 * user-defined equals/hashCode during member lookup.
 */
public final class JavaEsmInstanceExpandoIdentitySmokeTestMain {
    private JavaEsmInstanceExpandoIdentitySmokeTestMain() {
    }

    public static void main(String[] args) {
        RecursiveEquals left = new RecursiveEquals();
        RecursiveEquals right = new RecursiveEquals();
        JavaEsmGlobal.__qin_member_set__(left, "marker", true);
        Object missing = JavaEsmGlobal.__qin_member_get__(right, "marker");
        if (missing != null) {
            throw new IllegalStateException("Expando property leaked across equal-looking objects: " + missing);
        }
        if (RecursiveEquals.equalsCalls != 0) {
            throw new IllegalStateException("Expando lookup invoked equals " + RecursiveEquals.equalsCalls + " times");
        }
        System.out.println("JavaEsmInstanceExpandoIdentitySmokeTestMain passed.");
    }

    private static final class RecursiveEquals {
        private static int equalsCalls;

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object other) {
            equalsCalls++;
            JavaEsmGlobal.__qin_member_get__(this, "marker");
            return this == other;
        }
    }
}
