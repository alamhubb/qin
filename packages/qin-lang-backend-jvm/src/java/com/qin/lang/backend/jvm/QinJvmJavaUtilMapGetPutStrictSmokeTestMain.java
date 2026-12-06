package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java Map get/put calls preserve generic value types on the strict JVM
 * backend, so follow-up member calls stay statically dispatched.
 */
public final class QinJvmJavaUtilMapGetPutStrictSmokeTestMain {
    private QinJvmJavaUtilMapGetPutStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JavaMapValueProbe {
                  __qin_field_name: string

                  constructor(name: string) {
                    this.__qin_field_name = name
                  }

                  name(): string {
                    return this.__qin_field_name
                  }
                }

                class JavaUtilMapGetPutProbe {
                  static run(): string {
                    let cache: __QinJavaUtilHashMap<string, JavaMapValueProbe> = new __QinJavaUtilHashMap()
                    cache.put("k", new JavaMapValueProbe("ok"))
                    return cache.get("k").name()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("JavaUtilMapGetPutProbe");
            Object result = defined.getMethod("run").invoke(null);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected map result: " + result);
            }
            System.out.println("QinJvmJavaUtilMapGetPutStrictSmokeTestMain OK");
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
