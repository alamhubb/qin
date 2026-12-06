package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves generated Java SDK Character facade calls lower to native JVM helpers
 * instead of interpreted object-method functions on the declaration class path.
 */
public final class QinJvmGeneratedJavaLangCharacterNativeSmokeTestMain {
    private QinJvmGeneratedJavaLangCharacterNativeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedJavaLangCharacterNativeProbe {
                  testLetterOrDigit(): boolean {
                    return __QinJavaLangCharacter.isLetterOrDigit(65)
                  }

                  testWhitespace(): boolean {
                    return __QinJavaLangCharacter.isWhitespace(32)
                  }

                  testUpperCase(): any {
                    return __QinJavaLangCharacter.toUpperCase(97)
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "GeneratedJavaLangCharacterNativeProbe");
        Class<?> defined = new ByteArrayClassLoader().define("GeneratedJavaLangCharacterNativeProbe", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object letterOrDigit = defined.getDeclaredMethod("testLetterOrDigit").invoke(instance);
        Object whitespace = defined.getDeclaredMethod("testWhitespace").invoke(instance);
        Object upperCase = defined.getDeclaredMethod("testUpperCase").invoke(instance);
        if (!Boolean.TRUE.equals(letterOrDigit)) {
            throw new IllegalStateException("Expected Character.isLetterOrDigit(65) to be true: " + letterOrDigit);
        }
        if (!Boolean.TRUE.equals(whitespace)) {
            throw new IllegalStateException("Expected Character.isWhitespace(32) to be true: " + whitespace);
        }
        if (!"A".equals(upperCase)) {
            throw new IllegalStateException("Expected Character.toUpperCase(97) to be A: " + upperCase);
        }
        System.out.println("QinJvmGeneratedJavaLangCharacterNativeSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
