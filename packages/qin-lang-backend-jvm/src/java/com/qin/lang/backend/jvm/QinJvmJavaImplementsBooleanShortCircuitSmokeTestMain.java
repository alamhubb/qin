package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves the generated interface-check helper is statically boolean in strict
 * JVM short-circuit expressions.
 */
public final class QinJvmJavaImplementsBooleanShortCircuitSmokeTestMain {
    private QinJvmJavaImplementsBooleanShortCircuitSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JavaImplementsBooleanProbe {
                  __qin_field_value: any = null as any

                  check(): boolean {
                    return __qin_java_implements(this.__qin_field_value, "java.lang.Runnable") && true
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("JavaImplementsBooleanProbe");
            Object instance = defined.getConstructor().newInstance();
            Object result = defined.getMethod("check").invoke(instance);
            if (!(result instanceof Boolean value) || value) {
                throw new IllegalStateException("Unexpected interface-check result: " + result);
            }
            System.out.println("QinJvmJavaImplementsBooleanShortCircuitSmokeTestMain passed.");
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
