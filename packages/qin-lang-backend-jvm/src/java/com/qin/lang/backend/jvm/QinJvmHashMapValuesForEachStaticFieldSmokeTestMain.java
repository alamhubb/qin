package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves HashMap.values() preserves the value type through for...of so generated
 * Java TS can read fields on the loop item without dynamic member lookup.
 */
public final class QinJvmHashMapValuesForEachStaticFieldSmokeTestMain {
    private QinJvmHashMapValuesForEachStaticFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class RuleStatProbe {
                  __qin_field_totalTime: number = 0.0
                }

                class HashMapValuesProbe {
                  __qin_field_stats: __QinJavaUtilHashMap<string, RuleStatProbe> = new __QinJavaUtilHashMap()

                  total(): number {
                    let first: RuleStatProbe = new RuleStatProbe()
                    first.__qin_field_totalTime = 2.0
                    let second: RuleStatProbe = new RuleStatProbe()
                    second.__qin_field_totalTime = 5.0
                    this.__qin_field_stats.put("a", first)
                    this.__qin_field_stats.put("b", second)
                    let totalTime: number = 0.0
                    for (const stat of this.__qin_field_stats.values()) {
                      totalTime += stat.__qin_field_totalTime
                    }
                    return totalTime
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("HashMapValuesProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object total = defined.getMethod("total").invoke(instance);
            if (!(total instanceof Number number) || number.doubleValue() != 7.0d) {
                throw new IllegalStateException("Unexpected HashMap.values total: " + total);
            }
            System.out.println("QinJvmHashMapValuesForEachStaticFieldSmokeTestMain passed.");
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
