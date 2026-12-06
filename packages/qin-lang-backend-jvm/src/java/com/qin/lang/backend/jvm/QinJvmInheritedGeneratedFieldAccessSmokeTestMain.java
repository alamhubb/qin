package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * Proves generated TS/JVM classes preserve TypeScript's public field default
 * across inheritance. A subclass may read an inherited generated field
 * directly; the JVM field must therefore not be emitted private.
 */
public final class QinJvmInheritedGeneratedFieldAccessSmokeTestMain {
    private QinJvmInheritedGeneratedFieldAccessSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class InheritedGeneratedFieldBase {
                  __qin_field_ready: boolean | null = false as any;

                  ready(): boolean {
                    return this.__qin_field_ready;
                  }
                }

                class InheritedGeneratedFieldChild extends InheritedGeneratedFieldBase {
                  run(): boolean {
                    return this.__qin_field_ready;
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> base = loader.define(
                "InheritedGeneratedFieldBase",
                compiled.get("InheritedGeneratedFieldBase"));
        Class<?> child = loader.define(
                "InheritedGeneratedFieldChild",
                compiled.get("InheritedGeneratedFieldChild"));

        int modifiers = base.getField("__qin_field_ready").getModifiers();
        if (!Modifier.isPublic(modifiers)) {
            throw new IllegalStateException("Generated default field is not public: " + modifiers);
        }

        Object instance = child.getDeclaredConstructor().newInstance();
        base.getField("__qin_field_ready").set(instance, Boolean.TRUE);
        Object result = child.getDeclaredMethod("run").invoke(instance);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected inherited generated field result: " + result);
        }

        System.out.println("QinJvmInheritedGeneratedFieldAccessSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
