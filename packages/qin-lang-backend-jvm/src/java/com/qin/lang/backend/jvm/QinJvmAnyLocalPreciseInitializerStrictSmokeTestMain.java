package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves an {@code any}-annotated local keeps a precise static initializer
 * type when the initializer proves one.
 */
public final class QinJvmAnyLocalPreciseInitializerStrictSmokeTestMain {
    private QinJvmAnyLocalPreciseInitializerStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class PreciseChild {
                  getName(): string {
                    return "ok"
                  }
                }

                class PreciseHolder {
                  getChild(): PreciseChild {
                    return new PreciseChild()
                  }

                  run(): string {
                    let child: any = this.getChild()
                    return child.getName()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> holderClass = loader.loadClass("PreciseHolder");
            Object holder = holderClass.getConstructor().newInstance();
            Object result = holderClass.getMethod("run").invoke(holder);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected precise initializer result: " + result);
            }
            System.out.println("QinJvmAnyLocalPreciseInitializerStrictSmokeTestMain OK");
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
