package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmGlobal;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Focused runtime smoke for generated class mirrors: if a source-level static
 * assignment cannot be represented by the JVM field type, the Class expando
 * value remains the source-visible property while the real static field is
 * still null.
 */
public final class QinJavaEsmClassStaticExpandoShadowSmokeTestMain {
    private QinJavaEsmClassStaticExpandoShadowSmokeTestMain() {
    }

    public static final class Box {
        public static Integer __qin_field_value;
    }

    public static void main(String[] args) {
        Map<String, Object> assigned = new LinkedHashMap<>();
        assigned.put("marker", "ok");

        JavaEsmGlobal.__qin_member_set__(Box.class, "value", assigned);
        Object read = JavaEsmGlobal.__qin_member_get__(Box.class, "value");
        if (read != assigned) {
            throw new IllegalStateException("Expected class expando to shadow null static field, got: " + read);
        }

        JavaEsmGlobal.__qin_member_set__(Box.class, "value", Integer.valueOf(3));
        Object rewritten = JavaEsmGlobal.__qin_member_get__(Box.class, "value");
        if (!Integer.valueOf(3).equals(rewritten)) {
            throw new IllegalStateException("Expected successful static field write to clear expando, got: "
                    + rewritten);
        }

        System.out.println("QinJavaEsmClassStaticExpandoShadowSmokeTestMain OK");
    }
}
