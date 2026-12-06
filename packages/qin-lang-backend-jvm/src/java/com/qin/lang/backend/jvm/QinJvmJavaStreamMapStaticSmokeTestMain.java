package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.List;
import java.util.Map;

/**
 * Proves generated TS Stream.map(Function) resolves statically.
 */
public final class QinJvmJavaStreamMapStaticSmokeTestMain {
    private QinJvmJavaStreamMapStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrays, __qin_java_functional } from "@qin/java-sdk-js";

                class JavaStreamMapProbe {
                  copy(items: any): any {
                    return __QinJavaUtilArrays.stream(items).map(__qin_java_functional((item) => {
                      return item;
                    })).toList();
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaStreamMapProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing JavaStreamMapProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("copy", Object.class)
                    .invoke(instance, List.of("a", "b"));
            if (!(result instanceof List<?> list) || list.size() != 2 || !"a".equals(list.get(0))) {
                throw new IllegalStateException("Unexpected stream map result: " + result);
            }
            System.out.println("QinJvmJavaStreamMapStaticSmokeTestMain OK");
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
