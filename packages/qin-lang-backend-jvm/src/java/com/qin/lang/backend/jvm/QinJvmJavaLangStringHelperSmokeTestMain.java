package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves the JVM declaration emitter understands the generated
 * __QinJavaLangString helper facade as a typed static Java SDK surface.
 */
public final class QinJvmJavaLangStringHelperSmokeTestMain {
    private QinJvmJavaLangStringHelperSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class QinJavaLangStringHelperService {
                  blankOrMissing(tokenName: string): boolean {
                    if (tokenName == null || __QinJavaLangString.isBlank(tokenName)) {
                      return true
                    }
                    return false
                  }

                  describe(text: string): string {
                    return __QinJavaLangString.format(
                      "%s:%d:%c:%s",
                      __QinJavaLangString.substring(text, 0, 2),
                      __QinJavaLangString.length(text),
                      __QinJavaLangString.charAt(text, 1),
                      __QinJavaLangString.equals(text, "abcd")
                    )
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "QinJavaLangStringHelperService");
        Class<?> defined = new ByteArrayClassLoader().define("QinJavaLangStringHelperService", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();

        Object nullResult = defined.getDeclaredMethod("blankOrMissing", String.class).invoke(instance, (Object) null);
        Object blankResult = defined.getDeclaredMethod("blankOrMissing", String.class).invoke(instance, "  ");
        Object textResult = defined.getDeclaredMethod("blankOrMissing", String.class).invoke(instance, "token");
        if (!Boolean.TRUE.equals(nullResult)
                || !Boolean.TRUE.equals(blankResult)
                || !Boolean.FALSE.equals(textResult)) {
            throw new IllegalStateException(
                    "Unexpected blank helper results: " + nullResult + ", " + blankResult + ", " + textResult);
        }

        Object description = defined.getDeclaredMethod("describe", String.class).invoke(instance, "abcd");
        if (!"ab:4:b:true".equals(description)) {
            throw new IllegalStateException("Unexpected string helper description: " + description);
        }

        System.out.println("QinJvmJavaLangStringHelperSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
