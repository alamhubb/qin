package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Reproduces the generated Subhuti selection shape where a Java interface
 * numeric constant initializes a primitive Qin/TS local used by comparisons.
 */
public final class QinJvmInterfaceConstantPrimitiveLocalSelectionSmokeTestMain {
    private QinJvmInterfaceConstantPrimitiveLocalSelectionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class Plan {
                  static __qin_field_NO_MATCH: number | null = __qin_binary__("-", 0.0, 2.0) as any;
                  static __qin_field_AMBIGUOUS: number | null = __qin_binary__("-", 0.0, 3.0) as any;
                }
                Plan.__qin_java_interface = true;

                class Selector {
                  run(size: number): number | null {
                    let selected: number = Plan.__qin_field_NO_MATCH;
                    for (let index: number = 0.0; __qin_binary__("<", index, size); index++) {
                      if (__qin_binary__("==", index, 1.0)) {
                        if (__qin_binary__(">=", selected, 0.0)) {
                          return Plan.__qin_field_AMBIGUOUS;
                        }
                        selected = index;
                      }
                    }
                    if (__qin_binary__(">=", selected, 0.0)) {
                      return selected;
                    }
                    return Plan.__qin_field_NO_MATCH;
                  }

                  nullSelection(): number | null {
                    let unknown: boolean = true;
                    return (unknown ? null : Plan.__qin_field_NO_MATCH);
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> selectorClass = loader.loadClass("Selector");
            Object selector = selectorClass.getDeclaredConstructor().newInstance();
            Method run = findSingleMethod(selectorClass, "run");
            assertDouble(run.invoke(selector, argumentFor(run, 0.0d)), -2.0d, "run(0)");
            assertDouble(run.invoke(selector, argumentFor(run, 2.0d)), 1.0d, "run(2)");
            Object nullResult = findSingleMethod(selectorClass, "nullSelection").invoke(selector);
            if (nullResult != null) {
                throw new IllegalStateException("nullSelection expected null but was " + nullResult);
            }
            System.out.println("QinJvmInterfaceConstantPrimitiveLocalSelectionSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static void assertDouble(Object actual, double expected, String label) {
        if (!(actual instanceof Double value) || value.doubleValue() != expected) {
            throw new IllegalStateException(label + " expected " + expected + " but was " + actual);
        }
    }

    private static Method findSingleMethod(Class<?> owner, String name) {
        Method found = null;
        for (Method method : owner.getDeclaredMethods()) {
            if (!name.equals(method.getName())) {
                continue;
            }
            if (found != null) {
                throw new IllegalStateException("Multiple methods named " + name);
            }
            found = method;
        }
        if (found == null) {
            throw new IllegalStateException("Missing method " + name);
        }
        return found;
    }

    private static Object argumentFor(Method method, double value) {
        Class<?> parameterType = method.getParameterTypes()[0];
        if (parameterType == double.class || parameterType == Double.class || parameterType == Object.class) {
            return Double.valueOf(value);
        }
        if (parameterType == int.class || parameterType == Integer.class) {
            return Integer.valueOf((int) value);
        }
        throw new IllegalStateException("Unsupported run parameter type: " + parameterType.getName());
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
