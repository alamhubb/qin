package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves finally-handler throwable locals do not collide with locals allocated
 * by the finally body itself.
 */
public final class QinJvmTryFinallyThrowableSlotSmokeTestMain {
    private QinJvmTryFinallyThrowableSlotSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class TryFinallyThrowableSlotService {
                  depth: number = 0

                  value(): any {
                    this.depth++
                    try {
                      return "ok"
                    } finally {
                      this.depth--
                    }
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "TryFinallyThrowableSlotService");
        Class<?> defined = new ByteArrayClassLoader().define("TryFinallyThrowableSlotService", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("value").invoke(instance);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected ok, got: " + result);
        }
        System.out.println("QinJvmTryFinallyThrowableSlotSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
