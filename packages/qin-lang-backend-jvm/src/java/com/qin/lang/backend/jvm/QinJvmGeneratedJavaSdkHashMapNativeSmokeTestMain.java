package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves generated Java SDK HashMap facades lower to native java.util.HashMap
 * on the JVM declaration path even when the generated facade class exists in
 * the same module graph.
 */
public final class QinJvmGeneratedJavaSdkHashMapNativeSmokeTestMain {
    private QinJvmGeneratedJavaSdkHashMapNativeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaUtilHashMap {
                }

                class GeneratedJavaSdkHashMapNativeProbe {
                  test(): any {
                    const map = new __QinJavaUtilHashMap()
                    map.put("token", "cached")
                    return map.get("token")
                  }

                  testKeySetForEach(): any {
                    const map = new __QinJavaUtilHashMap()
                    map.put("token", "cached")
                    const facts = new __QinJavaUtilHashMap()
                    const keyCount = map.keySet().size()
                    map.keySet().forEach(key => {
                      return facts.put(key, "seen")
                    })
                    return keyCount * 10 + facts.size()
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "GeneratedJavaSdkHashMapNativeProbe");
        Class<?> defined = new ByteArrayClassLoader().define("GeneratedJavaSdkHashMapNativeProbe", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("test").invoke(instance);
        Object forEachCount = defined.getDeclaredMethod("testKeySetForEach").invoke(instance);
        if (!"cached".equals(result)) {
            throw new IllegalStateException("Unexpected native HashMap result: " + result);
        }
        if (!(forEachCount instanceof Number count) || count.intValue() != 11) {
            throw new IllegalStateException("Unexpected keySet().forEach result: " + forEachCount);
        }
        System.out.println("QinJvmGeneratedJavaSdkHashMapNativeSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
