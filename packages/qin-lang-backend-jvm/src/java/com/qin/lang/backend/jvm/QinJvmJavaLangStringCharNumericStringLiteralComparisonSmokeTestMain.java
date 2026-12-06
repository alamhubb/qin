package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves Java char locals lowered from __QinJavaLangString.charAt compare
 * statically against one-character string literals on the JVM class path.
 */
public final class QinJvmJavaLangStringCharNumericStringLiteralComparisonSmokeTestMain {
    private QinJvmJavaLangStringCharNumericStringLiteralComparisonSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class CharNumericStringLiteralComparisonService {
                  matches(text: string): boolean {
                    let quote: number = __QinJavaLangString.charAt(text, 0)
                    return quote == "'"
                  }

                  literalLeft(text: string): boolean {
                    let quote: number = __QinJavaLangString.charAt(text, 0)
                    return "'" == quote
                  }

                  misses(text: string): boolean {
                    let quote: number = __QinJavaLangString.charAt(text, 0)
                    return quote != "'"
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "CharNumericStringLiteralComparisonService");
        Class<?> defined = new ByteArrayClassLoader().define("CharNumericStringLiteralComparisonService", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();

        Object match = defined.getDeclaredMethod("matches", String.class).invoke(instance, "'x");
        Object literalLeft = defined.getDeclaredMethod("literalLeft", String.class).invoke(instance, "'x");
        Object miss = defined.getDeclaredMethod("misses", String.class).invoke(instance, "\"x");
        if (!Boolean.TRUE.equals(match) || !Boolean.TRUE.equals(literalLeft) || !Boolean.TRUE.equals(miss)) {
            throw new IllegalStateException("Unexpected char/string literal comparison results: "
                    + match + ", " + literalLeft + ", " + miss);
        }

        System.out.println("QinJvmJavaLangStringCharNumericStringLiteralComparisonSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
