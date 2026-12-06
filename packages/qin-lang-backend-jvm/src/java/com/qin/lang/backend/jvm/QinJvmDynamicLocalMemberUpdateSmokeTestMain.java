package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves declaration bytecode supports updating a property on a local dynamic
 * object, e.g. stat.calls++.
 */
public final class QinJvmDynamicLocalMemberUpdateSmokeTestMain {
    private QinJvmDynamicLocalMemberUpdateSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class DynamicLocalMemberUpdateProbe {
                  count(): any {
                    const stat = { calls: 1 }
                    stat.calls++
                    return stat.calls
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "DynamicLocalMemberUpdateProbe");
        Class<?> defined = new ByteArrayClassLoader().define("DynamicLocalMemberUpdateProbe", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("count").invoke(instance);
        if (!(result instanceof Number number) || number.doubleValue() != 2.0d) {
            throw new IllegalStateException("Expected stat.calls++ to return 2, got " + result);
        }

        System.out.println("QinJvmDynamicLocalMemberUpdateSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
