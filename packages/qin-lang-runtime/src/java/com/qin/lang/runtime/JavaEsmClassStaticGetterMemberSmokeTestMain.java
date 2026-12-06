package com.qin.lang.runtime;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Proves generated class mirrors expose declared static no-arg methods as
 * fixed source-level getter properties before runtime method metadata is read.
 */
public final class JavaEsmClassStaticGetterMemberSmokeTestMain {
    private JavaEsmClassStaticGetterMemberSmokeTestMain() {
    }

    public static final class ConfigLookup {
        public static Object pseudoClassConfig() {
            Map<String, Object> values = new LinkedHashMap<>();
            values.put("hover", Map.of("filter", "brightness(1.15)"));
            values.put("active", Map.of("filter", "brightness(0.85)"));
            return values;
        }
    }

    public static void main(String[] args) {
        Object value = JavaEsmGlobal.__qin_member_get__(ConfigLookup.class, "pseudoClassConfig");
        if (!(value instanceof Map<?, ?> map) || map.size() != 2 || !map.containsKey("hover")) {
            throw new IllegalStateException("Expected static getter map, got: " + value);
        }

        Object entries = JavaEsmGlobal.__qin_call_method_array__("Object", "entries", new Object[] { value });
        if (!(entries instanceof java.util.List<?> list) || list.size() != 2) {
            throw new IllegalStateException("Expected two Object.entries results, got: " + entries);
        }

        System.out.println("JavaEsmClassStaticGetterMemberSmokeTestMain passed.");
    }
}
