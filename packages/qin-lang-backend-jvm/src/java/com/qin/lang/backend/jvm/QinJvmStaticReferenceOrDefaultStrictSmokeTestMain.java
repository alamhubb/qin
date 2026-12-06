package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves static reference {@code value || []} defaulting lowers to a JVM
 * non-null selection instead of JavaScript truthiness.
 */
public final class QinJvmStaticReferenceOrDefaultStrictSmokeTestMain {
    private QinJvmStaticReferenceOrDefaultStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class StaticReferenceOrDefaultProbe {
                  static size(values: string[]): number {
                    return (values || []).length
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("StaticReferenceOrDefaultProbe");
            Object emptyResult = probeClass.getMethod("size", Object[].class).invoke(null, new Object[] { null });
            Object filledResult = probeClass.getMethod("size", Object[].class).invoke(null, new Object[] { new Object[] { "a", "b" } });
            if (!(emptyResult instanceof Number emptyNumber)
                    || emptyNumber.intValue() != 0
                    || !(filledResult instanceof Number filledNumber)
                    || filledNumber.intValue() != 2) {
                throw new IllegalStateException(
                        "Unexpected static reference || results: " + emptyResult + ", " + filledResult);
            }
            System.out.println("QinJvmStaticReferenceOrDefaultStrictSmokeTestMain OK");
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
