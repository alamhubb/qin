package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java-generated Object[].slice(start, end) stays static.
 */
public final class QinJvmObjectArraySliceStaticSmokeTestMain {
    private QinJvmObjectArraySliceStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ObjectArraySliceProbe {
                  run(items: any[]): any {
                    return items.slice(Number(1.0), Number(3.0));
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "ObjectArraySliceProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing ObjectArraySliceProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("run", Object[].class)
                    .invoke(instance, (Object) new Object[] {"a", "b", "c", "d"});
            if (!(result instanceof Object[] array) || array.length != 2 || !"b".equals(array[0]) || !"c".equals(array[1])) {
                throw new IllegalStateException("Unexpected Object[].slice result: " + result);
            }
            System.out.println("QinJvmObjectArraySliceStaticSmokeTestMain OK");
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
