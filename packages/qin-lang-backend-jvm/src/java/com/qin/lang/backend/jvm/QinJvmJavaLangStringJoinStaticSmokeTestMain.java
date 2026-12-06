package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java TS __QinJavaLangString.join lowers to the fixed
 * java.lang.String static method instead of dynamic global lookup.
 */
public final class QinJvmJavaLangStringJoinStaticSmokeTestMain {
    private QinJvmJavaLangStringJoinStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaLangString, __QinJavaUtilArrayList } from "@qin/java-sdk-js";

                class JavaLangStringJoinStaticProbe {
                  run(): any {
                    const parts = new __QinJavaUtilArrayList();
                    parts.add("left");
                    parts.add("right");
                    return __QinJavaLangString.join("/", parts);
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader();
            for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
                loader.define(entry.getKey(), entry.getValue());
            }
            Class<?> defined = loader.loadClass("JavaLangStringJoinStaticProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("run").invoke(instance);
            if (!"left/right".equals(result)) {
                throw new IllegalStateException("Unexpected String.join result: " + result);
            }
            System.out.println("QinJvmJavaLangStringJoinStaticSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
