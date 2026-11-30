package com.qin.lang.runtime;

import java.util.Objects;

/**
 * JS Map/Set key semantics: primitives compare by value, objects by identity.
 */
final class JavaEsmIdentityKey {
    private final Object value;
    private final boolean identity;
    private final int identityHash;
    private final Object comparisonValue;

    private JavaEsmIdentityKey(Object value) {
        this.value = normalizeZero(value);
        this.identity = usesIdentity(value);
        this.identityHash = System.identityHashCode(value);
        this.comparisonValue = identity ? null : primitiveValue(this.value);
    }

    static JavaEsmIdentityKey of(Object value) {
        return new JavaEsmIdentityKey(value);
    }

    Object value() {
        return value;
    }

    private static boolean usesIdentity(Object value) {
        return value != null
                && !(value instanceof CharSequence)
                && !(value instanceof Number)
                && !(value instanceof Boolean)
                && !(value instanceof Character)
                && !(value instanceof JavaEsmSymbol.JavaSymbol);
    }

    private static Object normalizeZero(Object value) {
        if (value instanceof Double number && number == 0.0) return 0.0d;
        if (value instanceof Float number && number == 0.0f) return 0.0f;
        return value;
    }

    private static Object primitiveValue(Object value) {
        if (value instanceof CharSequence text) {
            return text.toString();
        }
        if (value instanceof Byte || value instanceof Short || value instanceof Integer || value instanceof Long) {
            return ((Number) value).longValue();
        }
        if (value instanceof Double || value instanceof Float) {
            double number = ((Number) value).doubleValue();
            if (number >= -0x1.0p63 && number < 0x1.0p63 && number == Math.rint(number)) {
                return (long) number;
            }
            return number;
        }
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof JavaEsmIdentityKey otherKey)) {
            return false;
        }
        if (identity || otherKey.identity) {
            return identity && otherKey.identity && value == otherKey.value;
        }
        return Objects.equals(comparisonValue, otherKey.comparisonValue);
    }

    @Override
    public int hashCode() {
        return identity ? identityHash : Objects.hashCode(comparisonValue);
    }
}
