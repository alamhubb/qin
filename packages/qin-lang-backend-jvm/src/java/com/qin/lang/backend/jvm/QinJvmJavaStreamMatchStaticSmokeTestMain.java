package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.List;
import java.util.Map;

/**
 * Proves generated TS Stream.allMatch stays on Java's static stream predicate
 * API instead of dynamic method dispatch.
 */
public final class QinJvmJavaStreamMatchStaticSmokeTestMain {
    private QinJvmJavaStreamMatchStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrays, __qin_java_functional } from "@qin/java-sdk-js";

                class JavaStreamMatchProbe {
                  allPresent(items: any): boolean {
                    return __QinJavaUtilArrays.stream(items).allMatch(__qin_java_functional((item) => {
                      return true;
                    }));
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration service = program.classDeclarations().stream()
                .filter(candidate -> "JavaStreamMatchProbe".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing JavaStreamMatchProbe declaration"));

        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(service.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("allPresent", Object.class)
                    .invoke(instance, List.of("a", "b"));
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected stream allMatch result: " + result);
            }
            System.out.println("QinJvmJavaStreamMatchStaticSmokeTestMain OK");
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
