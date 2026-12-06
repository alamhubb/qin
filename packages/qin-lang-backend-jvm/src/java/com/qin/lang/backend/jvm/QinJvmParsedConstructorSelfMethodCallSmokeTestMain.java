package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves parsed Qin constructors can call another method on the same class and
 * emit executable JVM .class bytecode.
 */
public final class QinJvmParsedConstructorSelfMethodCallSmokeTestMain {
    private QinJvmParsedConstructorSelfMethodCallSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class ParsedConstructorSelfMethodCallService {
                  __qin_field_value: string = "";

                  constructor() {
                    this.init("hello");
                  }

                  init(prefix: string): void {
                    this.__qin_field_value = prefix + " ";
                  }

                  label(name: string): string {
                    return this.__qin_field_value + name;
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "ParsedConstructorSelfMethodCallService");
        Class<?> defined = new ByteArrayClassLoader()
                .define("ParsedConstructorSelfMethodCallService", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();

        Object label = defined.getDeclaredMethod("label", String.class).invoke(instance, "qin");
        if (!"hello qin".equals(label)) {
            throw new IllegalStateException("Unexpected parsed constructor self-call result: " + label);
        }

        System.out.println("QinJvmParsedConstructorSelfMethodCallSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
