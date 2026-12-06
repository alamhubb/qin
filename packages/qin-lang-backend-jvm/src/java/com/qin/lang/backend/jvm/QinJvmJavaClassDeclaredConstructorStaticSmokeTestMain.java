package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated Java Class<T> facade aliases lower to static java.lang.Class calls.
 */
public final class QinJvmJavaClassDeclaredConstructorStaticSmokeTestMain {
    private QinJvmJavaClassDeclaredConstructorStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JavaClassDeclaredConstructorStaticProbe {
                  accept(clazz: __QinJavaLangClass): string {
                    const ctor = clazz.getDeclaredConstructor()
                    return "ok"
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        Class<?> probeClass = new ByteArrayClassLoader().define(
                "JavaClassDeclaredConstructorStaticProbe",
                compiled.get("JavaClassDeclaredConstructorStaticProbe"));
        Object result = probeClass.getMethod("accept", Class.class)
                .invoke(probeClass.getDeclaredConstructor().newInstance(), String.class);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Unexpected result: " + result);
        }

        System.out.println("QinJvmJavaClassDeclaredConstructorStaticSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        Class<?> define(String name, byte[] bytecode) {
            return defineClass(name, bytecode, 0, bytecode.length);
        }
    }
}
