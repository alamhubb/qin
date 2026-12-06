package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Map.computeIfAbsent keeps the static generic value type.
 */
public final class QinJvmMapComputeIfAbsentGenericStaticSmokeTestMain {
    private QinJvmMapComputeIfAbsentGenericStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilHashMap, __qin_java_functional } from "@qin/java-sdk-js";

                class MapComputeIfAbsentGenericProbe {
                  run(): any {
                    let memo: __QinJavaUtilHashMap<string, __QinJavaUtilHashMap<number, string>> = new __QinJavaUtilHashMap();
                    let created: __QinJavaUtilHashMap<number, string> = new __QinJavaUtilHashMap();
                    memo.computeIfAbsent("x", __qin_java_functional((ignored) => {
                      return created;
                    })).put(1.0, "ok");
                    return memo.get("x").get(1.0);
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "MapComputeIfAbsentGenericProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing MapComputeIfAbsentGenericProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("run").invoke(instance);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected computeIfAbsent result: " + result);
            }
            System.out.println("QinJvmMapComputeIfAbsentGenericStaticSmokeTestMain OK");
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
