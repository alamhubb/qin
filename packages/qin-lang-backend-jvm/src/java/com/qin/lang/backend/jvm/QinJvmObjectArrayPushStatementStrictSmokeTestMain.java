package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a statically typed TS array push statement is lowered to a fixed
 * array append helper instead of a dynamic JavaScript method call.
 */
public final class QinJvmObjectArrayPushStatementStrictSmokeTestMain {
    private QinJvmObjectArrayPushStatementStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ObjectArrayPushStatementProbe {
                  static run(): number {
                    const values: string[] = []
                    values.push("alpha")
                    values.push("beta")
                    return values.length
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> probeClass = loader.loadClass("ObjectArrayPushStatementProbe");
            Object result = probeClass.getMethod("run").invoke(null);
            if (!(result instanceof Number number) || number.intValue() != 2) {
                throw new IllegalStateException("Unexpected array push result: " + result);
            }
            System.out.println("QinJvmObjectArrayPushStatementStrictSmokeTestMain OK");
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
