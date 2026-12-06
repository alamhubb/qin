package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.runtime.JavaEsmSetObject;

import java.util.Map;

/**
 * Proves a statically known object condition such as {@code if (set)}
 * lowers to a JVM null check instead of JavaScript truthiness.
 */
public final class QinJvmStaticReferenceConditionStrictSmokeTestMain {
    private QinJvmStaticReferenceConditionStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class StaticReferenceConditionProbe {
                  static hasValue(set?: Set<string>): boolean {
                    if (set) {
                      return true
                    }
                    return false
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("StaticReferenceConditionProbe");
            Object falseResult = probeClass.getMethod("hasValue", JavaEsmSetObject.class).invoke(null, new Object[] { null });
            Object trueResult = probeClass.getMethod("hasValue", JavaEsmSetObject.class).invoke(null, new JavaEsmSetObject());
            if (!Boolean.FALSE.equals(falseResult) || !Boolean.TRUE.equals(trueResult)) {
                throw new IllegalStateException(
                        "Unexpected static reference condition results: " + falseResult + ", " + trueResult);
            }
            System.out.println("QinJvmStaticReferenceConditionStrictSmokeTestMain OK");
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
