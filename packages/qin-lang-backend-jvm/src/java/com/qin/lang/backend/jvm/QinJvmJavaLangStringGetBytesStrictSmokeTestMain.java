package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves __QinJavaLangString.getBytes lowers through a static Java SDK facade
 * instead of falling through to the dynamic JavaEsmGlobal receiver path.
 */
public final class QinJvmJavaLangStringGetBytesStrictSmokeTestMain {
    private QinJvmJavaLangStringGetBytesStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JavaLangStringGetBytesProbe {
                  static size(text: string): number {
                    let bytes: number[] = __QinJavaLangString.getBytes(text, __QinJavaNioCharsetStandardCharsets.UTF_8)
                    return bytes.length
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "JavaLangStringGetBytesProbe");
        Class<?> defined = new ByteArrayClassLoader().define("JavaLangStringGetBytesProbe", classBytes);
        Object size = defined.getDeclaredMethod("size", String.class).invoke(null, "qin");
        if (!(size instanceof Double value) || value.doubleValue() != 3.0d) {
            throw new IllegalStateException("Unexpected UTF-8 byte length: " + size);
        }

        System.out.println("QinJvmJavaLangStringGetBytesStrictSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
