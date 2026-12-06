package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves a declaration class keeps a same-class helper method whose body uses
 * Date.now(), so callers do not compile before their helper has been lowered.
 */
public final class QinJvmDateNowHelperMethodSmokeTestMain {
    private QinJvmDateNowHelperMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class DateNowHelperProbe {
                  private stamp(): any {
                    return Date.now()
                  }

                  check(): any {
                    return this.stamp()
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "DateNowHelperProbe".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing DateNowHelperProbe class"));
        boolean hasStamp = declaration.methods().stream()
                .anyMatch(method -> "stamp".equals(method.name()) && method.parameters().isEmpty());
        if (!hasStamp) {
            throw new IllegalStateException("Expected Date.now() helper method to be lowered");
        }

        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "DateNowHelperProbe");
        Class<?> defined = new ByteArrayClassLoader().define("DateNowHelperProbe", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("check").invoke(instance);
        if (!(result instanceof Number number) || number.doubleValue() <= 0) {
            throw new IllegalStateException("Expected Date.now() numeric result, got " + result);
        }

        System.out.println("QinJvmDateNowHelperMethodSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
