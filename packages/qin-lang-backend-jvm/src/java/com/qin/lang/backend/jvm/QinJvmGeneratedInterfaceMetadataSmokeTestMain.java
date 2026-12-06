package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TypeScript metadata such as
 * {@code __qin_java_interface} and {@code __qin_java_interfaces} lowers to
 * real JVM interface bytecode instead of JS-only structural metadata.
 */
public final class QinJvmGeneratedInterfaceMetadataSmokeTestMain {
    private QinJvmGeneratedInterfaceMetadataSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class RuntimeContract {
                  value(): string {
                    return "default";
                  }
                }
                RuntimeContract.__qin_java_interface = true;

                class RuntimeImpl {
                  value(): string {
                    return "implemented";
                  }
                }
                RuntimeImpl.__qin_java_interfaces = ["RuntimeContract"];

                class RuntimeConsumer {
                  run(runtime: RuntimeContract): string {
                    return runtime.value();
                  }

                  make(): string {
                    return this.run(new RuntimeImpl());
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> contract = loader.define("RuntimeContract", compiled.get("RuntimeContract"));
        Class<?> impl = loader.define("RuntimeImpl", compiled.get("RuntimeImpl"));
        Class<?> consumer = loader.define("RuntimeConsumer", compiled.get("RuntimeConsumer"));
        if (!contract.isInterface()) {
            throw new IllegalStateException("RuntimeContract did not compile as a JVM interface.");
        }
        if (!contract.isAssignableFrom(impl)) {
            throw new IllegalStateException("RuntimeImpl did not implement RuntimeContract.");
        }
        Object instance = consumer.getDeclaredConstructor().newInstance();
        Object result = consumer.getDeclaredMethod("make").invoke(instance);
        if (!"implemented".equals(result)) {
            throw new IllegalStateException("Unexpected interface dispatch result: " + result);
        }
        System.out.println("QinJvmGeneratedInterfaceMetadataSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
