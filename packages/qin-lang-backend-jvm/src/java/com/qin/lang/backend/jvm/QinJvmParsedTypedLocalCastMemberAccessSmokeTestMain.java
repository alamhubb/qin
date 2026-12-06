package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a TypeScript-style typed local preserves its class receiver type.
 */
public final class QinJvmParsedTypedLocalCastMemberAccessSmokeTestMain {
    private QinJvmParsedTypedLocalCastMemberAccessSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ProbeRecord {
                  __qin_field_line: number = 7

                  equals(other: any): boolean {
                    if (!__qin_instanceof__(other, ProbeRecord)) return false
                    const typedOther: ProbeRecord = other
                    return typedOther.__qin_field_line == this.__qin_field_line
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define("ProbeRecord", compiled.get("ProbeRecord"));
        Object left = probeClass.getDeclaredConstructor().newInstance();
        Object right = probeClass.getDeclaredConstructor().newInstance();
        Object equalResult = probeClass.getMethod("equals", Object.class).invoke(left, right);
        Object falseResult = probeClass.getMethod("equals", Object.class).invoke(left, "not-a-record");
        if (!Boolean.TRUE.equals(equalResult) || !Boolean.FALSE.equals(falseResult)) {
            throw new IllegalStateException("Unexpected typed local cast member access result: "
                    + equalResult + ", " + falseResult);
        }

        System.out.println("QinJvmParsedTypedLocalCastMemberAccessSmokeTestMain passed.");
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
