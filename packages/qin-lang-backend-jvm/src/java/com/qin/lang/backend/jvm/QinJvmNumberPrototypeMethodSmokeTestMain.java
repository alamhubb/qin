package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated JVM declaration classes lower JavaScript Number prototype
 * instance calls such as Math.random().toString(36) through the standard JS
 * runtime method dispatcher.
 */
public final class QinJvmNumberPrototypeMethodSmokeTestMain {
    private QinJvmNumberPrototypeMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class NumberPrototypeProbe {
                  token(): string {
                    return Math.random().toString(36)
                  }

                  fixed(): string {
                    const value = 12.34
                    return value.toFixed(1)
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define("NumberPrototypeProbe", compiled.get("NumberPrototypeProbe"));
        Object probe = probeClass.getDeclaredConstructor().newInstance();

        Object token = probeClass.getMethod("token").invoke(probe);
        if (!(token instanceof String tokenText) || tokenText.isBlank()) {
            throw new IllegalStateException("Expected Math.random().toString(36) to return a non-empty string, got " + token);
        }

        Object fixed = probeClass.getMethod("fixed").invoke(probe);
        if (!"12.3".equals(fixed)) {
            throw new IllegalStateException("Expected Number.toFixed(1) to return 12.3, got " + fixed);
        }

        System.out.println("QinJvmNumberPrototypeMethodSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
