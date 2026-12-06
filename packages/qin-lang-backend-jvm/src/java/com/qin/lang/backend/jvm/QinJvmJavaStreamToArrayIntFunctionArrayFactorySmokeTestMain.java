package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.List;
import java.util.Map;

/**
 * Proves Java Stream.toArray(IntFunction) can call a generated TS array factory
 * without treating the factory as a JavaScript constructor.
 */
public final class QinJvmJavaStreamToArrayIntFunctionArrayFactorySmokeTestMain {
    private QinJvmJavaStreamToArrayIntFunctionArrayFactorySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrays, __qin_java_functional, __qin_java_new_array__ } from "@qin/java-sdk-js";

                class JavaStreamToArrayIntFunctionArrayFactoryProbe {
                  static size(items: any): any {
                    let result: any = __QinJavaUtilArrays.stream(items).map(__qin_java_functional((item) => {
                      return item;
                    })).toArray(((...__qin_args) => __qin_java_new_array__("java.lang.Object[]", (__qin_args.length === 0 ? 0 : Number(__qin_args[0])))));
                    return result.length;
                  }

                  static ints(items: any): any {
                    return __QinJavaUtilArrays.stream(items).mapToInt(__qin_java_functional((item) => {
                      return item;
                    })).toArray();
                  }

                  static directInts(): any {
                    const result = __qin_java_new_array__("[I", 3);
                    result[0] = 7;
                    result[1] = 8;
                    result[2] = 9;
                    return result;
                  }

                  static nestedIntArrays(items: any): any {
                    return __QinJavaUtilArrays.stream(items).map(__qin_java_functional((item) => {
                      return item;
                    })).toArray(((...__qin_args) => __qin_java_new_array__("[[I", (__qin_args.length === 0 ? 0 : Number(__qin_args[0])))));
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaStreamToArrayIntFunctionArrayFactoryProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Missing JavaStreamToArrayIntFunctionArrayFactoryProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object result = defined.getDeclaredMethod("size", Object.class)
                    .invoke(null, List.of("a", "b", "c"));
            if (!(result instanceof Number number) || number.intValue() != 3) {
                throw new IllegalStateException("Unexpected Stream.toArray(IntFunction) result: " + result);
            }
            Object intArrayResult = defined.getDeclaredMethod("ints", Object.class)
                    .invoke(null, List.of(4, 5, 6));
            if (!(intArrayResult instanceof int[] values)
                    || values.length != 3
                    || values[0] != 4
                    || values[1] != 5
                    || values[2] != 6) {
                throw new IllegalStateException("Unexpected IntStream.toArray() result: " + intArrayResult);
            }
            Object directIntArrayResult = defined.getDeclaredMethod("directInts")
                    .invoke(null);
            if (!(directIntArrayResult instanceof int[] directValues)
                    || directValues.length != 3
                    || directValues[0] != 7
                    || directValues[1] != 8
                    || directValues[2] != 9) {
                throw new IllegalStateException("Unexpected direct int[] result: " + directIntArrayResult);
            }
            Object nestedResult = defined.getDeclaredMethod("nestedIntArrays", Object.class)
                    .invoke(null, List.of(new int[] {1, 2}, new int[] {3, 4}));
            if (!(nestedResult instanceof int[][] nestedValues)
                    || nestedValues.length != 2
                    || nestedValues[0][0] != 1
                    || nestedValues[1][1] != 4) {
                throw new IllegalStateException("Unexpected nested int[][] result: " + nestedResult);
            }
            System.out.println("QinJvmJavaStreamToArrayIntFunctionArrayFactorySmokeTestMain OK");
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
