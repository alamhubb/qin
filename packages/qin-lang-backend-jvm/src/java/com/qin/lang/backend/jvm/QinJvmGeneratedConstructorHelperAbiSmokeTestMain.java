package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TypeScript-style overload constructors keep their helper
 * method ABI when a variadic constructor dispatches to __qin_constructor_*.
 */
public final class QinJvmGeneratedConstructorHelperAbiSmokeTestMain {
    private QinJvmGeneratedConstructorHelperAbiSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ConstructorHelperAbiProbe {
                  __qin_field_name: string | null = null as any

                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length === 1) {
                      const name: any = __qin_args[0]
                      this.__qin_constructor_ConstructorHelperAbiProbe_1_0(name)
                      return
                    }
                    throw new Error("Unsupported constructor")
                  }

                  __qin_constructor_ConstructorHelperAbiProbe_1_0(name: string): void {
                    this.__qin_field_name = name
                  }

                  static create(name: string): any {
                    return new ConstructorHelperAbiProbe(name)
                  }

                  getName(): any {
                    return this.__qin_field_name
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define("ConstructorHelperAbiProbe", compiled.get("ConstructorHelperAbiProbe"));
        Object probe = probeClass.getMethod("create", String.class).invoke(null, "qin");
        Object result = probeClass.getMethod("getName").invoke(probe);
        if (!"qin".equals(result)) {
            throw new IllegalStateException("Expected constructor helper to set name, got " + result);
        }

        System.out.println("QinJvmGeneratedConstructorHelperAbiSmokeTestMain OK");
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
