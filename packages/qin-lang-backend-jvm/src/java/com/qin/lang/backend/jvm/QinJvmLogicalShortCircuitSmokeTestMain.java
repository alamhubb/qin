package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves declaration JVM emission preserves JavaScript/TypeScript && and ||
 * short-circuit semantics. The inactive side must not be evaluated when the
 * left side already determines the result.
 */
public final class QinJvmLogicalShortCircuitSmokeTestMain {
    private QinJvmLogicalShortCircuitSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class LogicalShortCircuitProbe {
                  okOr(value: any): boolean {
                    return value == null || value.isEof();
                  }

                  okAnd(value: any): any {
                    return value != null && value.isEof();
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "LogicalShortCircuitProbe");
        Class<?> probeClass = new ByteArrayClassLoader()
                .define("LogicalShortCircuitProbe", classBytes);
        Object probe = probeClass.getDeclaredConstructor().newInstance();

        Object orResult = probeClass.getDeclaredMethod("okOr", Object.class).invoke(probe, new Object[]{null});
        if (!Boolean.TRUE.equals(orResult)) {
            throw new IllegalStateException("Unexpected || result: " + orResult);
        }
        Object andResult = probeClass.getDeclaredMethod("okAnd", Object.class).invoke(probe, new Object[]{null});
        if (andResult != null && !Boolean.FALSE.equals(andResult)) {
            throw new IllegalStateException("Unexpected && result: " + andResult);
        }

        System.out.println("QinJvmLogicalShortCircuitSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
