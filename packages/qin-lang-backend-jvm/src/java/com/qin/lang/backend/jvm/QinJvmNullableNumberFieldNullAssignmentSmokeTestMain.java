package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves null assignment to nullable boxed numeric fields stays a JVM reference
 * null and does not unbox through Number.doubleValue().
 */
public final class QinJvmNullableNumberFieldNullAssignmentSmokeTestMain {
    private QinJvmNullableNumberFieldNullAssignmentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = """
                    class NullableNumberFieldNullAssignmentProbe {
                      __qin_field_index: number | null = null as any

                      constructor() {
                        this.__qin_field_index = null
                      }

                      indexOrDefault(): number {
                        if (__qin_binary__("==", this.__qin_field_index, null)) {
                          return 4.0
                        }
                        return this.__qin_field_index
                      }
                    }
                    """;

            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "NullableNumberFieldNullAssignmentProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing nullable field probe"));
            QinIrFieldDeclaration indexField = declaration.fields().stream()
                    .filter(candidate -> "__qin_field_index".equals(candidate.name()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing nullable number field"));
            if (!"java.lang.Double".equals(indexField.type().binaryName())) {
                throw new IllegalStateException("Expected boxed nullable number field, got " + indexField.type());
            }

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("NullableNumberFieldNullAssignmentProbe");
            Object instance = defined.getConstructor().newInstance();
            Object result = defined.getMethod("indexOrDefault").invoke(instance);
            if (!(result instanceof Double value) || value.doubleValue() != 4.0d) {
                throw new IllegalStateException("Unexpected nullable field default result: " + result);
            }
            System.out.println("QinJvmNullableNumberFieldNullAssignmentSmokeTestMain OK");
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
