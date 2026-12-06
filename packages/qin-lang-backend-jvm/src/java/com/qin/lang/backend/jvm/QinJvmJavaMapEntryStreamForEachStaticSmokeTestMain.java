package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Map.entrySet() element types survive Arrays.stream(...).toList() into for-of bodies.
 */
public final class QinJvmJavaMapEntryStreamForEachStaticSmokeTestMain {
    private QinJvmJavaMapEntryStreamForEachStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrayList, __QinJavaUtilArrays, __QinJavaUtilHashMap, __QinJavaUtilList } from "@qin/java-sdk-js";

                class JavaMapEntryStreamForEachProbe {
                  firstValueSize(): any {
                    let map: __QinJavaUtilHashMap<string, __QinJavaUtilList<string>> = new __QinJavaUtilHashMap();
                    let values: __QinJavaUtilArrayList<string> = new __QinJavaUtilArrayList();
                    values.add("x");
                    map.put("a", values);
                    for (const entry of __QinJavaUtilArrays.stream(map.entrySet()).toList()) {
                      return entry.getValue().size();
                    }
                    return 0;
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaMapEntryStreamForEachProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing JavaMapEntryStreamForEachProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("firstValueSize").invoke(instance);
            if (!(result instanceof Number number) || number.intValue() != 1) {
                throw new IllegalStateException("Unexpected entry value size: " + result);
            }
            System.out.println("QinJvmJavaMapEntryStreamForEachStaticSmokeTestMain OK");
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
