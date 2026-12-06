package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves declared static getters used as properties are invoked before a
 * static Object.entries call reaches the JVM runtime.
 */
public final class QinJvmDeclaredStaticGetterObjectEntriesSmokeTestMain {
    private QinJvmDeclaredStaticGetterObjectEntriesSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ConfigLookup {
                  static get pseudoClassConfig() {
                    return {
                      hover: { filter: "brightness(1.15)" },
                      active: { filter: "brightness(0.85)" }
                    }
                  }
                }

                class StaticGetterEntriesProbe {
                  static run(): any {
                    const entries = Object.entries(ConfigLookup.pseudoClassConfig)
                    return entries.length
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> probeClass = loader.loadClass("StaticGetterEntriesProbe");
        Object result = probeClass.getDeclaredMethod("run").invoke(null);
        if (!(result instanceof Number number) || number.intValue() != 2) {
            throw new IllegalStateException("Expected two static getter entries, got: " + result);
        }

        System.out.println("QinJvmDeclaredStaticGetterObjectEntriesSmokeTestMain passed.");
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
