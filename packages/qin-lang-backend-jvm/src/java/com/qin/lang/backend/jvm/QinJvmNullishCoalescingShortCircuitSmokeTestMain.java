package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves declaration JVM emission preserves JavaScript/TypeScript ??
 * short-circuit semantics. The right side must execute only when the left side
 * is null-like.
 */
public final class QinJvmNullishCoalescingShortCircuitSmokeTestMain {
    private QinJvmNullishCoalescingShortCircuitSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class NullishCoalescingShortCircuitProbe {
                  keepLeft(value: any): any {
                    return value ?? this.fail();
                  }

                  useFallback(value: any): any {
                    return value ?? "fallback";
                  }

                  keepFalsy(value: any): any {
                    return value ?? this.fail();
                  }

                  fail(): any {
                    throw new Error("inactive nullish branch executed");
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "NullishCoalescingShortCircuitProbe");
        Class<?> probeClass = new ByteArrayClassLoader()
                .define("NullishCoalescingShortCircuitProbe", classBytes);
        Object probe = probeClass.getDeclaredConstructor().newInstance();

        Object leftResult = probeClass.getDeclaredMethod("keepLeft", Object.class).invoke(probe, "left");
        if (!"left".equals(leftResult)) {
            throw new IllegalStateException("Unexpected ?? left result: " + leftResult);
        }
        Object fallbackResult = probeClass.getDeclaredMethod("useFallback", Object.class).invoke(probe, new Object[]{null});
        if (!"fallback".equals(fallbackResult)) {
            throw new IllegalStateException("Unexpected ?? fallback result: " + fallbackResult);
        }
        Object falsyResult = probeClass.getDeclaredMethod("keepFalsy", Object.class).invoke(probe, Boolean.FALSE);
        if (!Boolean.FALSE.equals(falsyResult)) {
            throw new IllegalStateException("Unexpected ?? falsy result: " + falsyResult);
        }

        System.out.println("QinJvmNullishCoalescingShortCircuitSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
