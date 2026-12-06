package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves declaration JVM emission keeps JavaScript array access semantics for
 * rest-parameter arrays. Reading args[1] with zero actual arguments must yield
 * null-like undefined semantics instead of throwing Java
 * ArrayIndexOutOfBoundsException.
 */
public final class QinJvmRestArgumentOutOfRangeSmokeTestMain {
    private QinJvmRestArgumentOutOfRangeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class RestArgumentOutOfRangeProbe {
                  name(...args: any[]): any {
                    return typeof args[1] === "string" ? args[1] : "<unknown>";
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "RestArgumentOutOfRangeProbe");
        Class<?> probeClass = new ByteArrayClassLoader()
                .define("RestArgumentOutOfRangeProbe", classBytes);
        Object probe = probeClass.getDeclaredConstructor().newInstance();
        Object result = probeClass.getDeclaredMethod("name", Object[].class).invoke(probe, new Object[]{new Object[0]});
        if (!"<unknown>".equals(result)) {
            throw new IllegalStateException("Unexpected out-of-range rest argument result: " + result);
        }

        System.out.println("QinJvmRestArgumentOutOfRangeSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
