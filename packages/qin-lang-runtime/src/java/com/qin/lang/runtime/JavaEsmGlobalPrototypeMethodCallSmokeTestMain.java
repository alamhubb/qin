package com.qin.lang.runtime;

/**
 * Proves Java prototype method values support Function.prototype.call-style
 * receiver binding in the Qin runtime.
 */
public final class JavaEsmGlobalPrototypeMethodCallSmokeTestMain {
    private JavaEsmGlobalPrototypeMethodCallSmokeTestMain() {
    }

    public static void main(String[] args) {
        Sample sample = new Sample("ok");
        Object method = JavaEsmGlobal.__qin_member_get__(sample, "value");
        Object result = JavaEsmGlobal.__qin_call_method_array__(
                method,
                "call",
                new Object[] {sample});
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Unexpected prototype call result: " + result);
        }
        System.out.println("JavaEsmGlobalPrototypeMethodCallSmokeTestMain OK");
    }

    public static final class Sample {
        private final String value;

        public Sample(String value) {
            this.value = value;
        }

        public Object value() {
            return value;
        }
    }
}
