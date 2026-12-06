package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS nullable boolean fields remain statically boolean in
 * strict JVM short-circuit expressions.
 */
public final class QinJvmBoxedBooleanShortCircuitStaticSmokeTestMain {
    private QinJvmBoxedBooleanShortCircuitStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class BoxedBooleanShortCircuitProbe {
                  __qin_field_enabled: boolean | null = false as any

                  constructor(enabled: boolean) {
                    this.__qin_field_enabled = enabled
                  }

                  hasConstraints(): boolean {
                    return false || this.__qin_field_enabled
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "BoxedBooleanShortCircuitProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing BoxedBooleanShortCircuitProbe declaration"));
            QinIrFieldDeclaration field = declaration.fields().stream()
                    .filter(candidate -> "__qin_field_enabled".equals(candidate.name()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing nullable boolean field"));
            if (!"java.lang.Boolean".equals(field.type().binaryName())) {
                throw new IllegalStateException("Expected boxed nullable boolean field, got " + field.type());
            }

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("BoxedBooleanShortCircuitProbe");
            Object instance = defined.getConstructor(boolean.class).newInstance(true);
            Object result = defined.getMethod("hasConstraints").invoke(instance);
            if (!(result instanceof Boolean value) || !value) {
                throw new IllegalStateException("Unexpected boxed boolean short-circuit result: " + result);
            }
            System.out.println("QinJvmBoxedBooleanShortCircuitStaticSmokeTestMain passed.");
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
