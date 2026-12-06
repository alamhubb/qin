package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves __QinJavaLangString.regionMatches is a static Java SDK facade on the
 * strict JVM backend, not a dynamic global receiver lookup.
 */
public final class QinJvmJavaLangStringRegionMatchesStrictSmokeTestMain {
    private QinJvmJavaLangStringRegionMatchesStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JavaLangStringRegionMatchesProbe {
                  static ok(): boolean {
                    return __QinJavaLangString.regionMatches("abcdef", 2.0, "cd", 0.0, 2.0)
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            byte[] classBytes = new QinJvmDeclarationClassEmitter()
                    .compileSingleClass(program, "JavaLangStringRegionMatchesProbe");
            Class<?> defined = new ByteArrayClassLoader()
                    .define("JavaLangStringRegionMatchesProbe", classBytes);
            Object result = defined.getMethod("ok").invoke(null);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected regionMatches result: " + result);
            }
            System.out.println("QinJvmJavaLangStringRegionMatchesStrictSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
