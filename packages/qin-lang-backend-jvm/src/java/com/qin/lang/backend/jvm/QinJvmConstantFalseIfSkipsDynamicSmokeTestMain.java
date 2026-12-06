package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves compile-time-only generated TS branches such as if (false) do not
 * force unreachable dynamic helpers into strict JVM class emission.
 */
public final class QinJvmConstantFalseIfSkipsDynamicSmokeTestMain {
    private QinJvmConstantFalseIfSkipsDynamicSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ConstantFalseIfSkipsDynamicProbe {
                  run(): string {
                    if (false) {
                      const compileOnly: any = {}
                      compileOnly.Option(() => {
                        return this.run()
                      })
                    }
                    return "ok"
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("ConstantFalseIfSkipsDynamicProbe");
            Object probe = probeClass.getConstructor().newInstance();
            Object result = probeClass.getMethod("run").invoke(probe);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected constant-false result: " + result);
            }
            System.out.println("QinJvmConstantFalseIfSkipsDynamicSmokeTestMain OK");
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
