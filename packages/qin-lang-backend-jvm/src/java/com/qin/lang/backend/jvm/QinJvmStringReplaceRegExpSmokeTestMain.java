package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.regex.Pattern;

/**
 * Proves string.replace(RegExp, replacement) stays on Qin's JS string builtin
 * path instead of reflecting to java.lang.String.replace(CharSequence, ...).
 */
public final class QinJvmStringReplaceRegExpSmokeTestMain {
    private QinJvmStringReplaceRegExpSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class QinStringReplaceRegExpService {
                  quote(input: string): string {
                    return "\\\\Q" + input.replace(new RegExp("\\\\\\\\E", "g"), "\\\\E\\\\\\\\E\\\\Q") + "\\\\E";
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "QinStringReplaceRegExpService");
        Class<?> defined = new ByteArrayClassLoader().define("QinStringReplaceRegExpService", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();

        assertQuote(defined, instance, "/");
        assertQuote(defined, instance, "a\\Eb");

        System.out.println("QinJvmStringReplaceRegExpSmokeTestMain OK");
    }

    private static void assertQuote(Class<?> defined, Object instance, String value) throws Exception {
        Object result = defined.getDeclaredMethod("quote", String.class).invoke(instance, value);
        String expected = Pattern.quote(value);
        if (!expected.equals(result)) {
            throw new IllegalStateException("Expected " + expected + " for " + value + ", got: " + result);
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
