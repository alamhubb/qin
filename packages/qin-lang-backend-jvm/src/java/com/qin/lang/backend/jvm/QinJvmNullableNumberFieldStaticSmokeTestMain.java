package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS nullable number fields remain statically numeric on the
 * strict JVM .class path after a null guard.
 */
public final class QinJvmNullableNumberFieldStaticSmokeTestMain {
    private QinJvmNullableNumberFieldStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class NullableNumberFieldProbe {
                  __qin_field_index: number | null = null as any

                  constructor(index: number) {
                    this.__qin_field_index = index
                  }

                  endOffset(): number {
                    if (__qin_binary__("==", this.__qin_field_index, null)) {
                      return 0.0
                    }
                    return __qin_binary__("+", this.__qin_field_index, 2.0)
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "NullableNumberFieldProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing NullableNumberFieldProbe declaration"));
            QinIrFieldDeclaration indexField = declaration.fields().stream()
                    .filter(candidate -> "__qin_field_index".equals(candidate.name()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing nullable number field"));
            if (!"java.lang.Double".equals(indexField.type().binaryName())) {
                throw new IllegalStateException("Expected boxed nullable number field, got " + indexField.type());
            }

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("NullableNumberFieldProbe");
            Object instance = defined.getConstructor(double.class).newInstance(3.0d);
            Object result = defined.getMethod("endOffset").invoke(instance);
            if (!(result instanceof Double value) || value.doubleValue() != 5.0d) {
                throw new IllegalStateException("Unexpected nullable number sum result: " + result);
            }
            System.out.println("QinJvmNullableNumberFieldStaticSmokeTestMain passed.");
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
