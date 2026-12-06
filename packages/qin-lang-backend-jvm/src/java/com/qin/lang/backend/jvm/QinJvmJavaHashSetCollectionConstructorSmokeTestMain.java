package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java-style HashSet(Collection) constructors preserve the
 * source collection's value entries on the declaration-class JVM path.
 */
public final class QinJvmJavaHashSetCollectionConstructorSmokeTestMain {
    private QinJvmJavaHashSetCollectionConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JavaHashSetCollectionConstructorProbe {
                  check(): boolean {
                    let values: __QinJavaUtilList<number | null> = new __QinJavaUtilArrayList();
                    values.add(0);
                    values.add(1);
                    let distinct: __QinJavaUtilHashSet<number | null> = new __QinJavaUtilHashSet(values);
                    return __qin_binary__("==", distinct.size(), __qin_collection_size__(values))
                        && distinct.contains(0)
                        && distinct.contains(1);
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaHashSetCollectionConstructorProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing probe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("check").invoke(instance);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected HashSet(Collection) result: " + result);
            }
            System.out.println("QinJvmJavaHashSetCollectionConstructorSmokeTestMain OK");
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
