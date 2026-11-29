package com.qin.lang.runtime;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JavaEsmJsonResponseSmokeTestMain {
    public static void main(String[] args) {
        check("123", JavaEsmJson.stringify(123.0));
        check("1.25", JavaEsmJson.stringify(1.25));
        check("1.0E30", JavaEsmJson.stringify(1e30));
        check("-1.0E30", JavaEsmJson.stringify(-1e30));
        check("9.223372036854776E18", JavaEsmJson.stringify(0x1.0p63));
        check("null", JavaEsmJson.stringify(Double.POSITIVE_INFINITY));
        check("null", JavaEsmJson.stringify(Double.NaN));
        check("null", JavaEsmJson.stringify(Float.NEGATIVE_INFINITY));
        check("432.123456789012345678", JavaEsmJson.stringify(new BigDecimal("432.123456789012345678")));
        Map<String, Object> leaf = Map.of("id", 1);
        check("[{\"id\":1},{\"id\":1}]", JavaEsmJson.stringify(List.of(leaf, leaf)));
        Map<String, Object> circular = new LinkedHashMap<>();
        circular.put("self", circular);
        expectCircular(circular);
        Object[] array = new Object[1];
        array[0] = array;
        expectCircular(array);
        System.out.println("JavaEsmJsonResponseSmokeTestMain passed");
    }

    private static void expectCircular(Object value) {
        try {
            JavaEsmJson.stringify(value);
            throw new AssertionError("Expected circular JSON rejection");
        } catch (IllegalArgumentException expected) {
            check("Cannot stringify circular JSON structure", expected.getMessage());
        }
    }

    private static void check(String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
}
