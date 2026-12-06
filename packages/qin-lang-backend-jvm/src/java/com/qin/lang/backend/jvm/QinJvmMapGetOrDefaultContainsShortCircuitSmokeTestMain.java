package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Map.getOrDefault keeps its generic value type before a chained
 * collection contains call participates in static short-circuit boolean logic.
 */
public final class QinJvmMapGetOrDefaultContainsShortCircuitSmokeTestMain {
    private QinJvmMapGetOrDefaultContainsShortCircuitSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class MapGetOrDefaultContainsShortCircuitProbe {
                  static check(ruleName: string): boolean {
                    let references: __QinJavaUtilHashMap<string, __QinJavaUtilHashSet<string>> = new __QinJavaUtilHashMap();
                    let members: __QinJavaUtilHashSet<string> = new __QinJavaUtilHashSet();
                    members.add(ruleName);
                    references.put(ruleName, members);
                    return (0 > 1 || references.getOrDefault(ruleName, new __QinJavaUtilHashSet()).contains(ruleName));
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "MapGetOrDefaultContainsShortCircuitProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing MapGetOrDefaultContainsShortCircuitProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object result = defined.getDeclaredMethod("check", String.class).invoke(null, "Rule");
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected getOrDefault contains result: " + result);
            }
            System.out.println("QinJvmMapGetOrDefaultContainsShortCircuitSmokeTestMain OK");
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
