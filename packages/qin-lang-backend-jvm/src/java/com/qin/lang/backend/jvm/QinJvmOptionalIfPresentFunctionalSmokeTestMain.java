package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java TS Optional.of/empty return inference keeps
 * Optional.ifPresent on the static JDK Consumer path.
 */
public final class QinJvmOptionalIfPresentFunctionalSmokeTestMain {
    private QinJvmOptionalIfPresentFunctionalSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilHashMap, __QinJavaUtilOptional, __qin_java_functional } from "@qin/java-sdk-js";

                class OptionalIfPresentFunctionalProbe {
                  getFirst(enabled: boolean): any {
                    return enabled ? __QinJavaUtilOptional.of("ready") : __QinJavaUtilOptional.empty();
                  }

                  run(): any {
                    const seen = new __QinJavaUtilHashMap();
                    this.getFirst(true).ifPresent(__qin_java_functional((value) => {
                      return seen.put("value", value.toString());
                    }));
                    return seen.get("value");
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader();
            for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
                loader.define(entry.getKey(), entry.getValue());
            }
            Class<?> defined = loader.loadClass("OptionalIfPresentFunctionalProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("run").invoke(instance);
            if (!"ready".equals(result)) {
                throw new IllegalStateException("Unexpected Optional.ifPresent result: " + result);
            }
            System.out.println("QinJvmOptionalIfPresentFunctionalSmokeTestMain OK");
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
