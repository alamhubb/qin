package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves nullable number fields lowered as java.lang.Double still use a static
 * unbox/add/box update path for ++/-- on the strict JVM backend.
 */
public final class QinJvmBoxedNumericFieldUpdateStrictSmokeTestMain {
    private QinJvmBoxedNumericFieldUpdateStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class BoxedNumericFieldUpdateProbe {
                  __qin_field_count: number | null = null as any

                  constructor(count: number) {
                    this.__qin_field_count = count
                  }

                  post(): number {
                    return this.__qin_field_count++
                  }

                  pre(): number {
                    return ++this.__qin_field_count
                  }

                  current(): number {
                    return this.__qin_field_count
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "BoxedNumericFieldUpdateProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing BoxedNumericFieldUpdateProbe declaration"));
            QinIrFieldDeclaration countField = declaration.fields().stream()
                    .filter(candidate -> "__qin_field_count".equals(candidate.name()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing boxed count field"));
            if (!"java.lang.Double".equals(countField.type().binaryName())) {
                throw new IllegalStateException("Expected boxed number field, got " + countField.type());
            }

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass("BoxedNumericFieldUpdateProbe");
            Object instance = defined.getConstructor(double.class).newInstance(2.0d);
            Object post = defined.getMethod("post").invoke(instance);
            Object pre = defined.getMethod("pre").invoke(instance);
            Object current = defined.getMethod("current").invoke(instance);
            if (!Double.valueOf(2.0d).equals(post)
                    || !Double.valueOf(4.0d).equals(pre)
                    || !Double.valueOf(4.0d).equals(current)) {
                throw new IllegalStateException(
                        "Unexpected boxed numeric update results: " + post + ", " + pre + ", " + current);
            }
            System.out.println("QinJvmBoxedNumericFieldUpdateStrictSmokeTestMain OK");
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
