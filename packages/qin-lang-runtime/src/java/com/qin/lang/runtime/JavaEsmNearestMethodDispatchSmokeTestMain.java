package com.qin.lang.runtime;

/**
 * Proves dynamic method dispatch prefers the nearest concrete generated
 * superclass method over an older abstract/stub method with the same signature.
 */
public final class JavaEsmNearestMethodDispatchSmokeTestMain {
    private JavaEsmNearestMethodDispatchSmokeTestMain() {
    }

    public static void main(String[] args) {
        Object result = JavaEsmGlobal.__qin_call_method_array__(
                new GeneratedChild(),
                "canStartAssignmentExpression",
                new Object[]{"params", 1.0});
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected nearest generated method dispatch, got: " + result);
        }
        System.out.println("JavaEsmNearestMethodDispatchSmokeTestMain passed.");
    }

    public static class GeneratedPrimaryBase {
        public Object canStartAssignmentExpression(Object params, double lookaheadOffset) {
            throw new IllegalStateException("farther abstract stub should not be selected");
        }
    }

    public static class GeneratedAssignmentBase extends GeneratedPrimaryBase {
        @Override
        public Object canStartAssignmentExpression(Object params, double lookaheadOffset) {
            return Boolean.TRUE;
        }
    }

    public static final class GeneratedChild extends GeneratedAssignmentBase {
    }
}
