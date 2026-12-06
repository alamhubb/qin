package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves conditional null/class expressions keep the concrete receiver type for JVM emission.
 */
public final class QinJvmConditionalNullClassReceiverStaticSmokeTestMain {
    private QinJvmConditionalNullClassReceiverStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class ConditionalNullDebugger {
                  onRuleEnter(ruleName: string, tokenIndex: number): number {
                    return tokenIndex
                  }
                }

                class ConditionalNullClassReceiverProbe {
                  debugger: ConditionalNullDebugger = new ConditionalNullDebugger()

                  run(): number {
                    return (false ? null : this.debugger).onRuleEnter("rule", 7)
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("ConditionalNullDebugger", compiled.get("ConditionalNullDebugger"));
        Class<?> probeClass = loader.define(
                "ConditionalNullClassReceiverProbe",
                compiled.get("ConditionalNullClassReceiverProbe"));
        Object result = probeClass.getMethod("run").invoke(probeClass.getDeclaredConstructor().newInstance());
        if (!Double.valueOf(7).equals(result)) {
            throw new IllegalStateException("Unexpected result: " + result);
        }

        System.out.println("QinJvmConditionalNullClassReceiverStaticSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        Class<?> define(String name, byte[] bytecode) {
            return defineClass(name, bytecode, 0, bytecode.length);
        }
    }
}
