package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a generated class that implements generated Java interface metadata
 * receives JVM bridge methods for overload wrappers such as
 * {@code __qin_overload_canStartStaticRule_3_1}. Without this bridge, interface
 * dispatch enters the interface default wrapper instead of the implementation's
 * typed method.
 */
public final class QinJvmGeneratedInterfaceOverloadBridgeSmokeTestMain {
    private QinJvmGeneratedInterfaceOverloadBridgeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class RuntimeContract {
                  canStartStaticRule(...__qin_args: any[]): any {
                    if (__qin_args.length === 2) return this.__qin_overload_canStartStaticRule_2_0(__qin_args[0], __qin_args[1]);
                    if (__qin_args.length === 3) return this.__qin_overload_canStartStaticRule_3_1(__qin_args[0], __qin_args[1], __qin_args[2]);
                    return false;
                  }

                  __qin_overload_canStartStaticRule_2_0(ruleName: string, variantKey: any): any {
                    return false;
                  }

                  __qin_overload_canStartStaticRule_3_1(ruleName: string, variantKey: any, lookaheadOffset: number): any {
                    return this.__qin_overload_canStartStaticRule_2_0(ruleName, variantKey);
                  }
                }
                RuntimeContract.__qin_java_interface = true;

                class RuntimeImpl {
                  canStartStaticRule(ruleName: string, variantKey: any, lookaheadOffset: number): any {
                    return true;
                  }
                }
                RuntimeImpl.__qin_java_interfaces = ["RuntimeContract"];

                class RuntimeConsumer {
                  run(runtime: RuntimeContract): boolean {
                    return runtime.canStartStaticRule("ShiftExpression", null, 1);
                  }

                  make(): boolean {
                    return (new RuntimeImpl()).__qin_overload_canStartStaticRule_3_1("ShiftExpression", null, 1);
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
        if (impl.getDeclaredMethod(
                "__qin_overload_canStartStaticRule_3_1",
                String.class,
                Object.class,
                double.class).getReturnType() != boolean.class) {
            throw new IllegalStateException("RuntimeImpl overload bridge has the wrong JVM signature.");
        }
        Object instance = consumer.getDeclaredConstructor().newInstance();
        Object result = consumer.getDeclaredMethod("make").invoke(instance);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected interface overload bridge result: " + result);
        }
        System.out.println("QinJvmGeneratedInterfaceOverloadBridgeSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
