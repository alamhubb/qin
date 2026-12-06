package com.qin.lang.pipeline.cfa;

import com.qin.lang.ir.QinBuiltinRegistry;

public final class QinCfaBuiltinSpreadResolutionSmokeTestMain {
    private QinCfaBuiltinSpreadResolutionSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinBuiltinRegistry.BuiltinMethod method = QinBuiltinRegistry
                .resolveSpreadArguments("Global", "__qin_call_method__", 3)
                .orElseThrow(() -> new AssertionError("expected spread-aware call_method builtin"));
        if (!"__qin_call_method_array__".equals(method.jvmMethodName())) {
            throw new AssertionError("expected array-rest call_method builtin, got " + method.jvmMethodName());
        }
        if (!method.argumentKinds().contains(QinBuiltinRegistry.BuiltinArgKind.ARRAY_REST)) {
            throw new AssertionError("expected ARRAY_REST argument kind, got " + method.argumentKinds());
        }
        System.out.println("QinCfaBuiltinSpreadResolutionSmokeTestMain OK");
    }
}
