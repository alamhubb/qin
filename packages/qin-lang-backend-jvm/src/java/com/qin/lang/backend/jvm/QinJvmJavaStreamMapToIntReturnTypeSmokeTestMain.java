package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.List;
import java.util.Map;

/**
 * Proves generated TS preserves Java Stream return types and Stream.mapToInt(ToIntFunction) stays static.
 */
public final class QinJvmJavaStreamMapToIntReturnTypeSmokeTestMain {
    private QinJvmJavaStreamMapToIntReturnTypeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrays, __QinJavaUtilStream, __qin_java_functional } from "@qin/java-sdk-js";

                class JavaStreamMapToIntReturnTypeProbe {
                  targetItems(items: any): __QinJavaUtilStream<any> {
                    return __QinJavaUtilArrays.stream(items).map(__qin_java_functional((item) => {
                      return item;
                    }));
                  }

                  total(items: any): any {
                    return this.targetItems(items).mapToInt(__qin_java_functional((item) => {
                      return 1;
                    })).sum();
                  }

                  minimumOrDefault(items: any): any {
                    return this.targetItems(items).mapToInt(__qin_java_functional((item) => {
                      return 1;
                    })).min().orElse(-1);
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaStreamMapToIntReturnTypeProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing JavaStreamMapToIntReturnTypeProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("total", Object.class)
                    .invoke(instance, List.of("a", "b"));
            if (!(result instanceof Number number) || number.intValue() != 2) {
                throw new IllegalStateException("Unexpected mapToInt sum result: " + result);
            }
            Object emptyMinimum = defined.getDeclaredMethod("minimumOrDefault", Object.class)
                    .invoke(instance, List.of());
            if (!(emptyMinimum instanceof Number minimumNumber) || minimumNumber.intValue() != -1) {
                throw new IllegalStateException("Unexpected OptionalInt.orElse result: " + emptyMinimum);
            }
            System.out.println("QinJvmJavaStreamMapToIntReturnTypeSmokeTestMain OK");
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
