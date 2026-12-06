package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves declaration methods apply TypeScript-style default parameter
 * initializers before JVM execution reaches array methods such as some().
 */
public final class QinJvmDefaultParameterArraySmokeTestMain {
    private QinJvmDefaultParameterArraySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class DefaultParameterArrayProbe {
                  hasStop(name: string, stopTokens: any[] = []): boolean {
                    return stopTokens.some(stop => stop === name)
                  }

                  defaultFalse(): boolean {
                    return this.hasStop("RBrace")
                  }

                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "DefaultParameterArrayProbe");
        Class<?> defined = new ByteArrayClassLoader().define("DefaultParameterArrayProbe", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object defaultFalse = defined.getDeclaredMethod("defaultFalse").invoke(instance);
        if (!Boolean.FALSE.equals(defaultFalse)) {
            throw new IllegalStateException("Unexpected default-parameter array result: " + defaultFalse);
        }
        System.out.println("QinJvmDefaultParameterArraySmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
