package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS Map.computeIfAbsent callbacks lower through the fixed
 * JDK Function signature instead of dynamic method invocation.
 */
public final class QinJvmHashMapComputeIfAbsentFunctionalSmokeTestMain {
    private QinJvmHashMapComputeIfAbsentFunctionalSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilHashMap, __qin_java_functional } from "@qin/java-sdk-js";

                class HashMapComputeIfAbsentFunctionalProbe {
                  run(): any {
                    const ids = new __QinJavaUtilHashMap();
                    ids.put("seed", 7.0);
                    return ids.computeIfAbsent("next", __qin_java_functional((ignored) => {
                      return ids.size();
                    }));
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
            Class<?> defined = loader.loadClass("HashMapComputeIfAbsentFunctionalProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("run").invoke(instance);
            if (!(result instanceof Number number) || number.intValue() != 1) {
                throw new IllegalStateException("Unexpected computeIfAbsent result: " + result);
            }
            System.out.println("QinJvmHashMapComputeIfAbsentFunctionalSmokeTestMain OK");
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
