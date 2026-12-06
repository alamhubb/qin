package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves static Array.join on generated array literals lowers without dynamic
 * method dispatch on the strict JVM .class path.
 */
public final class QinJvmStaticArrayJoinSmokeTestMain {
    private QinJvmStaticArrayJoinSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedArrayJoinProbe {
                  __qin_field_name: any = "token" as any

                  text(): string {
                    return ["SubhutiTokenLookahead[", "is=", this.__qin_field_name, "]"].join("")
                  }

                  dashed(): string {
                    return ["a", "b", "c"].join("-")
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("GeneratedArrayJoinProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object text = defined.getMethod("text").invoke(instance);
            Object dashed = defined.getMethod("dashed").invoke(instance);
            if (!"SubhutiTokenLookahead[is=token]".equals(text) || !"a-b-c".equals(dashed)) {
                throw new IllegalStateException("Unexpected static Array.join results: " + text + ", " + dashed);
            }
            System.out.println("QinJvmStaticArrayJoinSmokeTestMain passed.");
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
