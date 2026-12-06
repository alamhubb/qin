package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves declaration JVM emission keeps JavaScript/TypeScript conditional
 * expressions lazy. The inactive branch must not execute merely because the
 * conditional was lowered through the Qin global builtin IR.
 */
public final class QinJvmConditionalLazyBranchSmokeTestMain {
    private QinJvmConditionalLazyBranchSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ConditionalLazyBranchProbe {
                  choose(flag: boolean): number {
                    return flag ? 1 : this.fail();
                  }

                  chooseTruthy(value: any): number {
                    return value ? 2 : this.fail();
                  }

                  fail(): number {
                    throw new Error("inactive conditional branch executed");
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "ConditionalLazyBranchProbe");
        Class<?> probeClass = new ByteArrayClassLoader()
                .define("ConditionalLazyBranchProbe", classBytes);
        Object probe = probeClass.getDeclaredConstructor().newInstance();
        Object result = probeClass.getDeclaredMethod("choose", boolean.class).invoke(probe, true);
        if (!Double.valueOf(1.0).equals(result)) {
            throw new IllegalStateException("Unexpected conditional result: " + result);
        }
        Object truthyResult = probeClass.getDeclaredMethod("chooseTruthy", Object.class).invoke(probe, "active");
        if (!Double.valueOf(2.0).equals(truthyResult)) {
            throw new IllegalStateException("Unexpected truthy conditional result: " + truthyResult);
        }

        System.out.println("QinJvmConditionalLazyBranchSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
