package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated JVM declaration classes support the standard
 * Class.prototype.method.apply(thisArg, args) shape emitted by TypeScript
 * parser wrappers when they delegate to an inherited parser method.
 */
public final class QinJvmClassPrototypeApplySmokeTestMain {
    private QinJvmClassPrototypeApplySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class PrototypeApplyBase {
                  join(prefix: string, suffix: string): string {
                    return prefix + suffix;
                  }

                  value(): string {
                    return "base";
                  }
                }

                class PrototypeApplyChild extends PrototypeApplyBase {
                  value(): string {
                    return (PrototypeApplyBase.prototype as any).value.apply(this, []);
                  }

                  run(): string {
                    return (PrototypeApplyBase.prototype as any).join.apply(this, ["qin", "-prototype"]);
                  }

                  runOverride(): string {
                    return this.value();
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("PrototypeApplyBase", compiled.get("PrototypeApplyBase"));
        Class<?> child = loader.define("PrototypeApplyChild", compiled.get("PrototypeApplyChild"));
        Object instance = child.getDeclaredConstructor().newInstance();
        Object result = child.getDeclaredMethod("run").invoke(instance);
        if (!"qin-prototype".equals(result)) {
            throw new IllegalStateException("Unexpected prototype apply result: " + result);
        }
        Object overrideResult = child.getDeclaredMethod("runOverride").invoke(instance);
        if (!"base".equals(overrideResult)) {
            throw new IllegalStateException("Unexpected prototype override apply result: " + overrideResult);
        }

        System.out.println("QinJvmClassPrototypeApplySmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
