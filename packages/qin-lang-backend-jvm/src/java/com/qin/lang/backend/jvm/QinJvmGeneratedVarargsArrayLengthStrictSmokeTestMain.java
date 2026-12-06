package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java varargs temp-array sizing keeps rest-array length static
 * in strict JVM .class compilation.
 */
public final class QinJvmGeneratedVarargsArrayLengthStrictSmokeTestMain {
    private QinJvmGeneratedVarargsArrayLengthStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class GeneratedVarargsArrayLengthProbe {
                      size(...__qin_args: any[]): number {
                        const __qin_varargs_values_0 = new Array(__qin_args.length - 1)
                        return __qin_varargs_values_0.length
                      }
                    }
                    """;

            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("GeneratedVarargsArrayLengthProbe");
            Object result = defined.getConstructor().newInstance().getClass().getMethod("size", Object[].class)
                    .invoke(defined.getConstructor().newInstance(), (Object) new Object[] {"fixed", "tail"});
            if (!(result instanceof Number number) || number.intValue() != 1) {
                throw new IllegalStateException("Unexpected generated varargs array length result: " + result);
            }
            System.out.println("QinJvmGeneratedVarargsArrayLengthStrictSmokeTestMain OK");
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
