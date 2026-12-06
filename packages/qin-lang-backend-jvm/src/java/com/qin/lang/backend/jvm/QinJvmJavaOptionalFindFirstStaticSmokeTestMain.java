package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Proves Stream<T>.findFirst().orElseThrow() keeps T for the next static member call.
 */
public final class QinJvmJavaOptionalFindFirstStaticSmokeTestMain {
    private QinJvmJavaOptionalFindFirstStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __QinJavaUtilArrays } from "@qin/java-sdk-js";

                class JavaOptionalFindFirstStaticItem {
                  gate(): string {
                    return "ok";
                  }
                }

                class JavaOptionalFindFirstStaticProbe {
                  firstGate(items: JavaOptionalFindFirstStaticItem[]): any {
                    return __QinJavaUtilArrays.stream(items).findFirst().orElseThrow().gate();
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> itemClass = loader.loadClass("JavaOptionalFindFirstStaticItem");
            Class<?> probeClass = loader.loadClass("JavaOptionalFindFirstStaticProbe");
            Object item = itemClass.getDeclaredConstructor().newInstance();
            Object itemArray = Array.newInstance(itemClass, 1);
            Array.set(itemArray, 0, item);
            Object probe = probeClass.getDeclaredConstructor().newInstance();
            Method firstGate = null;
            for (Method candidate : probeClass.getDeclaredMethods()) {
                if ("firstGate".equals(candidate.getName())) {
                    firstGate = candidate;
                    break;
                }
            }
            if (firstGate == null) {
                throw new IllegalStateException("Missing firstGate method");
            }
            Object result = firstGate.invoke(probe, itemArray);
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Unexpected Optional.findFirst result: " + result);
            }
            System.out.println("QinJvmJavaOptionalFindFirstStaticSmokeTestMain OK");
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
