package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS Map.forEach callbacks lower through the fixed JDK
 * BiConsumer signature instead of dynamic method invocation.
 */
public final class QinJvmHashMapForEachFunctionalSmokeTestMain {
    private QinJvmHashMapForEachFunctionalSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilHashMap, __qin_java_functional } from "@qin/java-sdk-js";

                class HashMapForEachFunctionalProbe {
                  run(): any {
                    const idsByName = new __QinJavaUtilHashMap();
                    const names = new __QinJavaUtilHashMap();
                    idsByName.put("alpha", 2.0);
                    idsByName.forEach(__qin_java_functional((name, id) => {
                      return names.put(id, name);
                    }));
                    return names.get(2.0);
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
            Class<?> defined = loader.loadClass("HashMapForEachFunctionalProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("run").invoke(instance);
            if (!"alpha".equals(result)) {
                throw new IllegalStateException("Unexpected forEach result: " + result);
            }
            System.out.println("QinJvmHashMapForEachFunctionalSmokeTestMain OK");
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
