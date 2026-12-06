package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java-generated Integer.getInteger(String, int) stays static.
 */
public final class QinJvmJavaLangIntegerGetIntegerStaticSmokeTestMain {
    private QinJvmJavaLangIntegerGetIntegerStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaLangInteger } from "@qin/java-sdk-js";

                class JavaLangIntegerGetIntegerProbe {
                  run(): number {
                    let value: number = __QinJavaLangInteger.getInteger("qin.missing.integer.property", 17.0);
                    return value;
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaLangIntegerGetIntegerProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing JavaLangIntegerGetIntegerProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("run").invoke(instance);
            if (!Double.valueOf(17.0).equals(result)) {
                throw new IllegalStateException("Unexpected Integer.getInteger result: " + result);
            }
            System.out.println("QinJvmJavaLangIntegerGetIntegerStaticSmokeTestMain OK");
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
