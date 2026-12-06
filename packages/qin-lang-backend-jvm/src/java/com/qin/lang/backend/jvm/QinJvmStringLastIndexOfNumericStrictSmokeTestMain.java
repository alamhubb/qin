package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves String.lastIndexOf emits as a numeric JVM call so comparisons such as
 * lastIndexOf(...) === -1 stay on the static boolean path.
 */
public final class QinJvmStringLastIndexOfNumericStrictSmokeTestMain {
    private QinJvmStringLastIndexOfNumericStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class StringLastIndexOfProbe {
                  static missing(text: string): boolean {
                    let lastBreakIndex: number = text.lastIndexOf("\\n")
                    return lastBreakIndex === -1
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "StringLastIndexOfProbe");
        Class<?> defined = new ByteArrayClassLoader().define("StringLastIndexOfProbe", classBytes);
        Object missing = defined.getDeclaredMethod("missing", String.class).invoke(null, "abc");
        Object present = defined.getDeclaredMethod("missing", String.class).invoke(null, "a\nb");
        if (!Boolean.TRUE.equals(missing) || !Boolean.FALSE.equals(present)) {
            throw new IllegalStateException("Unexpected lastIndexOf results: " + missing + ", " + present);
        }

        System.out.println("QinJvmStringLastIndexOfNumericStrictSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
