package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/** Proves generated Java regex matcher numeric field equality stays static on the JVM path. */
public final class QinJvmGeneratedJavaRegexMatcherStaticEqualitySmokeTestMain {
    private QinJvmGeneratedJavaRegexMatcherStaticEqualitySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaUtilRegexMatcher {
                  __regionEnd: number = 0
                  __lastMatchEnd: number = 0

                  __lastEndValue(): number {
                    return this.__lastMatchEnd
                  }

                  __matchAtRegionStart(): boolean {
                    return this.__lastEndValue() === this.__regionEnd
                  }
                }

                class GeneratedJavaRegexMatcherStaticEqualityProbe {
                  test(): boolean {
                    const matcher: __QinJavaUtilRegexMatcher = new __QinJavaUtilRegexMatcher()
                    return matcher.__matchAtRegionStart()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("GeneratedJavaRegexMatcherStaticEqualityProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("test").invoke(instance);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected regex matcher static equality result: " + result);
            }
            System.out.println("QinJvmGeneratedJavaRegexMatcherStaticEqualitySmokeTestMain passed.");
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
