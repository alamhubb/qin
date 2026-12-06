package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves declaration bytecode treats this.method as a bound method reference
 * when the property names a local declaration method.
 */
public final class QinJvmThisMethodPropertyReferenceSmokeTestMain {
    private QinJvmThisMethodPropertyReferenceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ThisMethodPropertyReferenceProbe {
                  label(value: any): string {
                    return "ok"
                  }

                  run(): any {
                    const fn = this.label
                    return fn("ignored")
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "ThisMethodPropertyReferenceProbe");
        Class<?> defined = new ByteArrayClassLoader().define("ThisMethodPropertyReferenceProbe", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("run").invoke(instance);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected bound this.method call to return ok, got " + result);
        }

        System.out.println("QinJvmThisMethodPropertyReferenceSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
