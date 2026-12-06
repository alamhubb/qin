package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves static method calls can appear as declaration expression statements.
 */
public final class QinJvmStaticMethodExpressionStatementSmokeTestMain {
    private QinJvmStaticMethodExpressionStatementSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class StaticMethodExpressionStatementProbe {
                  static value: any = null

                  run(): any {
                    StaticMethodExpressionStatementProbe.mark("ok")
                    return StaticMethodExpressionStatementProbe.value
                  }

                  static mark(value): any {
                    StaticMethodExpressionStatementProbe.value = value
                    return null
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "StaticMethodExpressionStatementProbe");
        Class<?> defined = new ByteArrayClassLoader().define(
                "StaticMethodExpressionStatementProbe",
                classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("run").invoke(instance);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Unexpected static expression statement result: " + result);
        }

        System.out.println("QinJvmStaticMethodExpressionStatementSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
