package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java-generated TS that writes boxed Integer map values as `number`
 * still keeps the Map.get result boxed for static null checks on the JVM path.
 */
public final class QinJvmBoxedNumericMapGetNullStaticSmokeTestMain {
    private QinJvmBoxedNumericMapGetNullStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class BoxedNumericMapGetNullProbe {
                  select(name: string): number {
                    let selectors: __QinJavaUtilHashMap<string, number> = new __QinJavaUtilHashMap();
                    selectors.put("hit", 7);
                    let selector: number = selectors.get(name);
                    if (selector != null) {
                      return selector;
                    }
                    return -1;
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "BoxedNumericMapGetNullProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing BoxedNumericMapGetNullProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object hit = defined.getDeclaredMethod("select", String.class).invoke(instance, "hit");
            Object miss = defined.getDeclaredMethod("select", String.class).invoke(instance, "miss");
            if (!Double.valueOf(7.0d).equals(hit) || !Double.valueOf(-1.0d).equals(miss)) {
                throw new IllegalStateException("Unexpected boxed numeric map get results: " + hit + ", " + miss);
            }
            System.out.println("QinJvmBoxedNumericMapGetNullStaticSmokeTestMain OK");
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
