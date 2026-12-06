package com.qin.runtime.core;

public final class QinDynamicSemanticModeLauncherSmokeTestMain {
    private QinDynamicSemanticModeLauncherSmokeTestMain() {
    }

    public static void main(String[] args) {
        String mode = System.getProperty("qin.dynamicSemanticMode", "");
        if (!"error".equalsIgnoreCase(mode)) {
            throw new IllegalStateException(
                    "Expected qin.dynamicSemanticMode=error from launcher JVM options, got: " + mode);
        }
        System.out.println("QinDynamicSemanticModeLauncherSmokeTestMain OK");
    }
}
