package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS QinJavaFunction variables call Function.apply statically.
 */
public final class QinJvmJavaFunctionApplyStaticSmokeTestMain {
    private QinJvmJavaFunctionApplyStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __qin_java_functional } from "@qin/java-sdk-js";

                class JavaFunctionApplyProbe {
                  call(): any {
                    let ensure: QinJavaFunction = __qin_java_functional((value) => {
                      return value;
                    });
                    return ensure.apply("ok");
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaFunctionApplyProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing JavaFunctionApplyProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("call").invoke(instance);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected Function.apply result: " + result);
            }
            System.out.println("QinJvmJavaFunctionApplyStaticSmokeTestMain OK");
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
