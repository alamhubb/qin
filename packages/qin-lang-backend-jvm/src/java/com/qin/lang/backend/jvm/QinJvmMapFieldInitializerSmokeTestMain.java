package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated JVM declaration classes initialize source-visible
 * JavaScript Map fields before methods call this.cache.set/get.
 */
public final class QinJvmMapFieldInitializerSmokeTestMain {
    private QinJvmMapFieldInitializerSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class MapFieldInitializerProbe {
                  private cache: Map<string, boolean> = new Map<string, boolean>();

                  run(): boolean {
                    this.cache.set("ok", true);
                    return this.cache.get("ok");
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Class<?> probe = new ByteArrayClassLoader().define(
                "MapFieldInitializerProbe",
                compiled.get("MapFieldInitializerProbe"));
        Object instance = probe.getDeclaredConstructor().newInstance();
        Object result = probe.getDeclaredMethod("run").invoke(instance);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected Map field initializer result: " + result);
        }

        System.out.println("QinJvmMapFieldInitializerSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
