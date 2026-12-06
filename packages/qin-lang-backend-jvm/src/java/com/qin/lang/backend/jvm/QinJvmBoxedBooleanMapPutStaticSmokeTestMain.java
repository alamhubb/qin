package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java TS for Map<K, Boolean>.put preserves boxed nullable
 * Boolean facts through null and boolean comparisons under the strict JVM gate.
 */
public final class QinJvmBoxedBooleanMapPutStaticSmokeTestMain {
    private QinJvmBoxedBooleanMapPutStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class BoxedBooleanMapPutProbe {
                  check(): boolean {
                    let nullable: __QinJavaUtilHashMap<string, boolean | null> = new __QinJavaUtilHashMap();
                    let next: boolean = true;
                    let previous: boolean | null = nullable.put("x", next);
                    return previous == null || previous != next;
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "BoxedBooleanMapPutProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing BoxedBooleanMapPutProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("check").invoke(instance);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected boxed Boolean map put result: " + result);
            }
            System.out.println("QinJvmBoxedBooleanMapPutStaticSmokeTestMain OK");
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
