package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves declaration return emission coerces expression results to the declared
 * JVM method signature before emitting the typed return opcode.
 */
public final class QinJvmDeclarationReturnCoercionSmokeTestMain {
    private QinJvmDeclarationReturnCoercionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class DeclarationReturnCoercionProbe {
                  anyFlag(): any {
                    return true
                  }

                  flag(): boolean {
                    return this.anyFlag()
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define(
                "DeclarationReturnCoercionProbe",
                compiled.get("DeclarationReturnCoercionProbe"));
        Object probe = probeClass.getDeclaredConstructor().newInstance();

        Object result = probeClass.getMethod("flag").invoke(probe);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected coerced boolean return true, got " + result);
        }

        System.out.println("QinJvmDeclarationReturnCoercionSmokeTestMain OK");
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
