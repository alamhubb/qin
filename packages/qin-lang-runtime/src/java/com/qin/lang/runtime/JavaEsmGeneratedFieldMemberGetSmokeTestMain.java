package com.qin.lang.runtime;

/**
 * Proves generated internal fields are read directly by member-get instead of
 * first scanning getter candidates. Parser/lexer generated TS frequently reads
 * names such as {@code __qin_field_token} on hot paths.
 */
public final class JavaEsmGeneratedFieldMemberGetSmokeTestMain {
    private JavaEsmGeneratedFieldMemberGetSmokeTestMain() {
    }

    public static void main(String[] args) {
        GeneratedFieldHolder holder = new GeneratedFieldHolder();
        Object value = JavaEsmGlobal.__qin_member_get__(holder, "__qin_field_token");
        if (!"token-value".equals(value)) {
            throw new IllegalStateException("Unexpected generated field value: " + value);
        }
        System.out.println("JavaEsmGeneratedFieldMemberGetSmokeTestMain passed.");
    }

    public static final class GeneratedFieldHolder {
        public Object __qin_field_token = "token-value";

        public Object get__qin_field_token() {
            throw new IllegalStateException("generated field read should not call synthetic getter");
        }
    }
}
