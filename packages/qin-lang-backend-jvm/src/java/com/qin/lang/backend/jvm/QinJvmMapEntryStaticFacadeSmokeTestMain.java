package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java TS can keep Map.Entry<K,V> typed through List storage
 * so entry.getKey()/getValue() compile as static JVM Map.Entry calls.
 */
public final class QinJvmMapEntryStaticFacadeSmokeTestMain {
    private QinJvmMapEntryStaticFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class MapEntryStaticFacadeProbe {
                  select(): string {
                    let map: __QinJavaUtilHashMap<number, string> = new __QinJavaUtilHashMap();
                    map.put(3, "three");
                    let entries: __QinJavaUtilList<__QinJavaUtilMapEntry<number, string>> = new __QinJavaUtilArrayList(map.entrySet());
                    let entry: __QinJavaUtilMapEntry<number, string> = __qin_collection_get__(entries, 0);
                    return entry.getKey() + ":" + entry.getValue();
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "MapEntryStaticFacadeProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing MapEntryStaticFacadeProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("select").invoke(instance);
            if (!"3:three".equals(result)) {
                throw new IllegalStateException("Unexpected Map.Entry static facade result: " + result);
            }
            System.out.println("QinJvmMapEntryStaticFacadeSmokeTestMain OK");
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
