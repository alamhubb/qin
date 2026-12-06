package com.qin.runtime.core;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinJavaSdkAliasSupport;

import java.util.List;

public final class QinModuleClassToolchainFingerprintSmokeTestMain {
    private QinModuleClassToolchainFingerprintSmokeTestMain() {
    }

    public static void main(String[] args) {
        List<String> classes = QinInMemoryJvmRunner.moduleClassToolchainFingerprintClassNames();
        requireContains(classes, QinJvmDeclarationClassEmitter.class.getName());
        requireContains(classes, QinJsBackend.class.getName());
        requireContains(classes, QinJavaSdkAliasSupport.class.getName());
        requireContains(classes, "com.qin.lang.ir.QinIrMethodDeclaration");
        requireContains(classes, "com.qin.lang.ir.QinIrParameter");
        System.out.println("QinModuleClassToolchainFingerprintSmokeTestMain passed.");
    }

    private static void requireContains(List<String> classes, String binaryName) {
        if (!classes.contains(binaryName)) {
            throw new IllegalStateException("module-class toolchain fingerprint does not cover " + binaryName);
        }
    }
}
