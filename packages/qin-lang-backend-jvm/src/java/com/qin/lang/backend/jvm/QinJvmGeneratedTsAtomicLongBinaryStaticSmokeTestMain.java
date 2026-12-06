package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS numeric helpers with AtomicLong results lower statically.
 */
public final class QinJvmGeneratedTsAtomicLongBinaryStaticSmokeTestMain {
    private QinJvmGeneratedTsAtomicLongBinaryStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __qin_binary__, __QinJavaUtilConcurrentAtomicLong } from "@qin/java-sdk-js";

                class GeneratedTsAtomicLongBinaryProbe {
                  __qin_field_hits: __QinJavaUtilConcurrentAtomicLong | null = null as any;
                  __qin_field_misses: __QinJavaUtilConcurrentAtomicLong | null = null as any;

                  constructor() {
                    this.__qin_field_hits = new __QinJavaUtilConcurrentAtomicLong(1.0);
                    this.__qin_field_misses = new __QinJavaUtilConcurrentAtomicLong(2.0);
                  }

                  getRequests(): number {
                    return __qin_binary__("+", this.__qin_field_hits.get(), this.__qin_field_misses.get());
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("GeneratedTsAtomicLongBinaryProbe");
            Object probe = probeClass.getConstructor().newInstance();
            Object result = probeClass.getMethod("getRequests").invoke(probe);
            if (!(result instanceof Number number) || number.doubleValue() != 3.0d) {
                throw new IllegalStateException("Unexpected AtomicLong request count: " + result);
            }
            System.out.println("QinJvmGeneratedTsAtomicLongBinaryStaticSmokeTestMain OK");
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
