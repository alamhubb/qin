package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS QinJavaBiFunction variables call BiFunction.apply statically.
 */
public final class QinJvmJavaBiFunctionApplyStaticSmokeTestMain {
    private QinJvmJavaBiFunctionApplyStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __qin_java_functional } from "@qin/java-sdk-js";

                class JavaBiFunctionApplyProbe {
                  call(): any {
                    let ensure: QinJavaBiFunction = __qin_java_functional((left, right) => {
                      return left + right;
                    });
                    return ensure.apply(2, 3);
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaBiFunctionApplyProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing JavaBiFunctionApplyProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("call").invoke(instance);
            if (!(result instanceof Number number) || number.doubleValue() != 5.0d) {
                throw new IllegalStateException("Unexpected BiFunction.apply result: " + result);
            }
            System.out.println("QinJvmJavaBiFunctionApplyStaticSmokeTestMain OK");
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
