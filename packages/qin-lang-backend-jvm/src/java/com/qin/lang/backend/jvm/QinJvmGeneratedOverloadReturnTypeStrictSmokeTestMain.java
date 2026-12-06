package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java-overload dispatchers keep static return types on JVM
 * by calling the selected __qin_overload_* implementation directly.
 */
public final class QinJvmGeneratedOverloadReturnTypeStrictSmokeTestMain {
    private QinJvmGeneratedOverloadReturnTypeStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedOverloadValue {
                  __qin_field_name: string

                  constructor(name: string) {
                    this.__qin_field_name = name
                  }

                  getName(): string {
                    return this.__qin_field_name
                  }
                }

                class GeneratedOverloadDispatchProbe {
                  readValue(...__qin_args: any[]): any {
                    return null
                  }

                  __qin_overload_readValue_2_0(name: string, suffix: string): GeneratedOverloadValue {
                    return new GeneratedOverloadValue(name)
                  }

                  pick(): string {
                    return this.readValue("ok", null).getName()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("GeneratedOverloadDispatchProbe");
            Object result = defined.getConstructor().newInstance().getClass().getMethod("pick")
                    .invoke(defined.getConstructor().newInstance());
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected generated overload result: " + result);
            }
            System.out.println("QinJvmGeneratedOverloadReturnTypeStrictSmokeTestMain OK");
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
