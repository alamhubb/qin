package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java StringBuilder facade calls stay static on the strict
 * JVM .class path even when the facade implementation itself is JS-shaped.
 */
public final class QinJvmStaticStringBuilderFacadeSmokeTestMain {
    private QinJvmStaticStringBuilderFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaLangStringBuilder {
                  __qin_field_text: string = ""

                  append(value: any): any {
                    this.__qin_field_text = this.__qin_field_text + value
                    return this
                  }

                  toString(): any {
                    return this.__qin_field_text
                  }
                }

                class StringBuilderFacadeProbe {
                  text(): string {
                    let sb: __QinJavaLangStringBuilder = new __QinJavaLangStringBuilder()
                    return sb.append("a").append("b").toString()
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("StringBuilderFacadeProbe");
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object text = defined.getMethod("text").invoke(instance);
            if (!"ab".equals(text)) {
                throw new IllegalStateException("Unexpected StringBuilder facade result: " + text);
            }
            System.out.println("QinJvmStaticStringBuilderFacadeSmokeTestMain passed.");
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
