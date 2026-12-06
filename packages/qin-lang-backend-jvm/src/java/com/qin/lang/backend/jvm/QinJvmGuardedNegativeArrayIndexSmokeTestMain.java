package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves declaration JVM emission preserves && guard semantics before a
 * right-hand array access. This mirrors Subhuti executeRuleWrapper's
 * ruleId >= 0 && indexedEnabled guard.
 */
public final class QinJvmGuardedNegativeArrayIndexSmokeTestMain {
    private QinJvmGuardedNegativeArrayIndexSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GuardedNegativeArrayIndexProbe {
                  values: any[];
                  enabled: boolean;

                  constructor() {
                    this.values = [];
                    this.enabled = true;
                  }

                  run(index: number): any {
                    if (index >= 0 && this.enabled) {
                      return this.values[index];
                    }
                    return "safe";
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "GuardedNegativeArrayIndexProbe");
        Class<?> probeClass = new ByteArrayClassLoader()
                .define("GuardedNegativeArrayIndexProbe", classBytes);
        Object probe = probeClass.getDeclaredConstructor().newInstance();
        Object result = probeClass.getDeclaredMethod("run", double.class).invoke(probe, -1.0);
        if (!"safe".equals(result)) {
            throw new IllegalStateException("Expected guarded negative index to skip right side, got: " + result);
        }

        System.out.println("QinJvmGuardedNegativeArrayIndexSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
