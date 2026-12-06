package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java-interface metadata preserves static field
 * initialization on the JVM declaration-class path.
 */
public final class QinJvmGeneratedInterfaceStaticFieldInitializerSmokeTestMain {
    private QinJvmGeneratedInterfaceStaticFieldInitializerSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class Plan {
                  static __qin_field_NO_MATCH: number | null = __qin_binary__("-", 0.0, 2.0) as any;
                }
                Plan.__qin_java_interface = true;

                class UsePlan {
                  read(): number {
                    let selected: number = Plan.__qin_field_NO_MATCH;
                    return selected;
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration plan = program.classDeclarations().stream()
                    .filter(candidate -> "Plan".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing Plan declaration"));
            if (!plan.interfaceClass()) {
                throw new IllegalStateException("Plan did not lower as a Java interface.");
            }
            QinIrFieldDeclaration noMatch = plan.fields().stream()
                    .filter(candidate -> "__qin_field_NO_MATCH".equals(candidate.name()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing NO_MATCH field"));
            if (!noMatch.staticField()) {
                throw new IllegalStateException("Interface field did not remain static in IR.");
            }

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            loader.loadClass("Plan");
            Class<?> usePlan = loader.loadClass("UsePlan");
            Object instance = usePlan.getDeclaredConstructor().newInstance();
            Object result = usePlan.getDeclaredMethod("read").invoke(instance);
            if (!(result instanceof Double value) || value.doubleValue() != -2.0d) {
                throw new IllegalStateException("Unexpected interface static field result: " + result);
            }
            System.out.println("QinJvmGeneratedInterfaceStaticFieldInitializerSmokeTestMain OK");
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
