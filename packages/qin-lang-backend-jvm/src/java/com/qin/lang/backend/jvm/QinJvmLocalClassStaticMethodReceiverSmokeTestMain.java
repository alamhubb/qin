package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves a generated class name used inside its own instance method lowers to
 * a static owner call when the target method is static.
 */
public final class QinJvmLocalClassStaticMethodReceiverSmokeTestMain {
    private QinJvmLocalClassStaticMethodReceiverSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class com_subhuti_parser_SubhutiTokenCache {
                  value(): any {
                    return com_subhuti_parser_SubhutiTokenCache.label()
                  }

                  static label(): any {
                    return "ok"
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "com_subhuti_parser_SubhutiTokenCache");
        Class<?> defined = new ByteArrayClassLoader().define(
                "com_subhuti_parser_SubhutiTokenCache",
                classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("value").invoke(instance);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Unexpected local static method result: " + result);
        }

        System.out.println("QinJvmLocalClassStaticMethodReceiverSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
