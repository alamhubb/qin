package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java TS string literal calls such as "═".repeat(60) lower
 * to the fixed string facade instead of dropping the containing method.
 */
public final class QinJvmStringLiteralRepeatStaticSmokeTestMain {
    private QinJvmStringLiteralRepeatStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class StringLiteralRepeatProbe {
                  banner(): string {
                    return "x".repeat(__QinJavaLangString.length(__QinJavaLangString.valueOf(123.0)))
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("StringLiteralRepeatProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object banner = defined.getMethod("banner").invoke(instance);
            if (!"xxxxx".equals(banner)) {
                throw new IllegalStateException("Unexpected string literal repeat result: " + banner);
            }
            System.out.println("QinJvmStringLiteralRepeatStaticSmokeTestMain passed.");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
