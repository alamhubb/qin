package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java char comparisons represented as number versus
 * one-character string literals lower to static numeric comparisons.
 */
public final class QinJvmNumericCharStringComparisonStrictSmokeTestMain {
    private QinJvmNumericCharStringComparisonStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class NumericCharStringComparisonProbe {
                  static isDigit(ch: number): boolean {
                    return ch >= "0" && ch <= "9"
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("NumericCharStringComparisonProbe");
            Object trueResult = probeClass.getMethod("isDigit", double.class).invoke(null, (double) '5');
            Object falseResult = probeClass.getMethod("isDigit", double.class).invoke(null, (double) 'x');
            if (!Boolean.TRUE.equals(trueResult) || !Boolean.FALSE.equals(falseResult)) {
                throw new IllegalStateException(
                        "Unexpected numeric char comparison results: " + trueResult + ", " + falseResult);
            }
            System.out.println("QinJvmNumericCharStringComparisonStrictSmokeTestMain OK");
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
