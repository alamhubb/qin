package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated JVM declaration methods preserve JavaScript arrow-function
 * lexical this when a local arrow mutates an instance field.
 */
public final class QinJvmArrowFunctionLexicalThisSmokeTestMain {
    private QinJvmArrowFunctionLexicalThisSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
        String source = """
                class ArrowLexicalThisProbe {
                  private cache = new Map<string, boolean>();

                  run(): boolean {
                    const finish = (value: boolean) => {
                      this.cache.set("ok", value);
                      return value;
                    };
                    return finish(true);
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        if (Boolean.getBoolean("qin.debug.arrowSmokeIr")) {
            System.out.println(program);
        }
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Class<?> probe = new ByteArrayClassLoader().define(
                "ArrowLexicalThisProbe",
                compiled.get("ArrowLexicalThisProbe"));
        Object instance = probe.getDeclaredConstructor().newInstance();
        Object result = probe.getDeclaredMethod("run").invoke(instance);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected arrow lexical this result: " + result);
        }

        System.out.println("QinJvmArrowFunctionLexicalThisSmokeTestMain passed.");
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
