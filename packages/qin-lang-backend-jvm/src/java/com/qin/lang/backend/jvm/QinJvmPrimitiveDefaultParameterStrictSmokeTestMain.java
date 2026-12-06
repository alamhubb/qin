package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves primitive default parameters rely on JVM default-argument padding
 * instead of emitting an impossible number/boolean null check in the method body.
 */
public final class QinJvmPrimitiveDefaultParameterStrictSmokeTestMain {
    private QinJvmPrimitiveDefaultParameterStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class PrimitiveDefaultParameterProbe {
                  accepts(value: number = 1): boolean {
                    return value === 1
                  }

                  run(): boolean {
                    return this.accepts(1) && !this.accepts(2)
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("PrimitiveDefaultParameterProbe");
            Object probe = probeClass.getConstructor().newInstance();
            Object result = probeClass.getMethod("run").invoke(probe);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected primitive default result: " + result);
            }
            System.out.println("QinJvmPrimitiveDefaultParameterStrictSmokeTestMain OK");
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
