package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java-generated TS that reads a List<Integer> as `number` keeps the
 * collection get result boxed for static null checks on the JVM path.
 */
public final class QinJvmBoxedNumericListGetNullStaticSmokeTestMain {
    private QinJvmBoxedNumericListGetNullStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class BoxedNumericListGetNullProbe {
                  select(index: number): number {
                    let values: __QinJavaUtilList<number> = new __QinJavaUtilArrayList();
                    values.add(7);
                    values.add(null);
                    let selected: number = __qin_collection_get__(values, index);
                    if (selected != null) {
                      return selected;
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
                    .filter(candidate -> "BoxedNumericListGetNullProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing BoxedNumericListGetNullProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object hit = defined.getDeclaredMethod("select", double.class).invoke(instance, 0.0d);
            Object miss = defined.getDeclaredMethod("select", double.class).invoke(instance, 1.0d);
            if (!Double.valueOf(7.0d).equals(hit) || !Double.valueOf(-1.0d).equals(miss)) {
                throw new IllegalStateException("Unexpected boxed numeric list get results: " + hit + ", " + miss);
            }
            System.out.println("QinJvmBoxedNumericListGetNullStaticSmokeTestMain OK");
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
