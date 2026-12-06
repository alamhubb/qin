package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java instanceof-pattern TS lowers assignment side effects through &&.
 */
public final class QinJvmInstanceofPatternShortCircuitAssignmentSmokeTestMain {
    private QinJvmInstanceofPatternShortCircuitAssignmentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class InstanceofPatternShortCircuitAssignmentProbe {
                  normalizeVariantKey(variantKey: any): any {
                    let number: __QinJavaLangNumber = null as any;
                    if (__qin_instanceof__(variantKey, __QinJavaLangNumber) && (number = variantKey, true)) {
                      return __QinJavaLangNumber.doubleValue(number);
                    }
                    return -1;
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define(
                "InstanceofPatternShortCircuitAssignmentProbe",
                compiled.get("InstanceofPatternShortCircuitAssignmentProbe"));
        Object probe = probeClass.getDeclaredConstructor().newInstance();
        Object accepted = probeClass.getMethod("normalizeVariantKey", Object.class)
                .invoke(probe, Integer.valueOf(42));
        if (!(accepted instanceof Number acceptedNumber) || acceptedNumber.doubleValue() != 42.0d) {
            throw new IllegalStateException("Expected assigned Number.doubleValue() result, got: " + accepted);
        }
        Object rejected = probeClass.getMethod("normalizeVariantKey", Object.class)
                .invoke(probe, "no");
        if (!(rejected instanceof Number rejectedNumber) || rejectedNumber.intValue() != -1) {
            throw new IllegalStateException("Expected rejected non-number result -1, got: " + rejected);
        }
        System.out.println("QinJvmInstanceofPatternShortCircuitAssignmentSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null || bytes.length == 0) {
                throw new IllegalStateException("Missing class bytes for " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
