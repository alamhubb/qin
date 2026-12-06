package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Focused smoke for generated Java-to-TS constructors shaped as
 * constructor(...__qin_args): reflection still needs a real no-arg JVM ABI.
 */
public final class QinJvmDeclarationClassRestConstructorNoArgBridgeSmokeTestMain {
    private QinJvmDeclarationClassRestConstructorNoArgBridgeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                class RestConstructorProbe {
                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length !== 0) {
                      throw new Error("Unsupported constructor arity");
                    }
                  }

                  value(): number {
                    return 42;
                  }
                }

                class RestConstructorChild extends RestConstructorProbe {
                  childValue(): number {
                    return 84;
                  }
                }
                """);
        Map<String, byte[]> classBytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        byte[] bytes = classBytes.get("RestConstructorProbe");
        if (bytes == null) {
            throw new IllegalStateException("Expected RestConstructorProbe class bytes, got " + classBytes.keySet());
        }
        Loader loader = new Loader(QinJvmDeclarationClassRestConstructorNoArgBridgeSmokeTestMain.class.getClassLoader());
        Class<?> probeClass = loader.define("RestConstructorProbe", bytes);
        Object instance = probeClass.getDeclaredConstructor().newInstance();
        Object value = probeClass.getMethod("value").invoke(instance);
        if (!(value instanceof Number number) || number.intValue() != 42) {
            throw new IllegalStateException("Expected no-arg rest constructor bridge value 42, got: " + value);
        }
        Class<?> objectArrayType = Class.forName("[Ljava.lang.Object;");
        probeClass.getDeclaredConstructor(objectArrayType);
        Class<?> childClass = loader.define("RestConstructorChild", requireClassBytes(classBytes, "RestConstructorChild"));
        Object child = childClass.getDeclaredConstructor().newInstance();
        Object childValue = childClass.getMethod("childValue").invoke(child);
        if (!(childValue instanceof Number childNumber) || childNumber.intValue() != 84) {
            throw new IllegalStateException("Expected child no-arg constructor value 84, got: " + childValue);
        }
        System.out.println("QinJvmDeclarationClassRestConstructorNoArgBridgeSmokeTestMain OK");
    }

    private static byte[] requireClassBytes(Map<String, byte[]> classBytes, String binaryName) {
        byte[] bytes = classBytes.get(binaryName);
        if (bytes == null) {
            throw new IllegalStateException("Expected " + binaryName + " class bytes, got " + classBytes.keySet());
        }
        return bytes;
    }

    private static final class Loader extends ClassLoader {
        private final Map<String, Class<?>> defined = new LinkedHashMap<>();

        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            Class<?> existing = defined.get(binaryName);
            if (existing != null) {
                return existing;
            }
            Class<?> type = defineClass(binaryName, bytes, 0, bytes.length);
            defined.put(binaryName, type);
            return type;
        }
    }
}
