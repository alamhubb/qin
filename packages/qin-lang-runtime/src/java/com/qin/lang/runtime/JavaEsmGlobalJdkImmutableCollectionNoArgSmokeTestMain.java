package com.qin.lang.runtime;

import java.util.Set;

/**
 * Proves JDK immutable collection implementations are not misclassified as
 * generated JS classes when invoking no-arg collection methods dynamically.
 */
public final class JavaEsmGlobalJdkImmutableCollectionNoArgSmokeTestMain {
    private JavaEsmGlobalJdkImmutableCollectionNoArgSmokeTestMain() {
    }

    public static void main(String[] args) {
        Object empty = JavaEsmGlobal.__qin_call_method_array__(
                Set.of("token"),
                "isEmpty",
                new Object[0]);
        if (!Boolean.FALSE.equals(empty)) {
            throw new IllegalStateException("Unexpected Set.of(...).isEmpty result: " + empty);
        }
        Object size = JavaEsmGlobal.__qin_call_method_array__(
                Set.of("token"),
                "size",
                new Object[0]);
        if (!(size instanceof Number number) || number.intValue() != 1) {
            throw new IllegalStateException("Unexpected Set.of(...).size result: " + size);
        }
        System.out.println("JavaEsmGlobalJdkImmutableCollectionNoArgSmokeTestMain OK");
    }
}
