package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TypeScript interface metadata can implement and override a
 * real Java nested interface that has a default method.
 */
public final class QinJvmJavaDefaultInterfaceMetadataSmokeTestMain {
    private QinJvmJavaDefaultInterfaceMetadataSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class RuntimeImpl {
                  callStaticRule(ruleName: string, variantKey: any): boolean {
                    return true;
                  }
                }
                RuntimeImpl.__qin_java_interfaces = ["com.qin.lang.backend.jvm.QinJvmJavaDefaultInterfaceMetadataSmokeTestMain$StaticRuntimeContract"];
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(
                QinJvmJavaDefaultInterfaceMetadataSmokeTestMain.class.getClassLoader());
        Class<?> impl = loader.define("RuntimeImpl", compiled.get("RuntimeImpl"));
        if (!StaticRuntimeContract.class.isAssignableFrom(impl)) {
            throw new IllegalStateException("RuntimeImpl did not implement the Java nested interface.");
        }
        if (impl.getDeclaredMethod("callStaticRule", String.class, Object.class).getReturnType() != boolean.class) {
            throw new IllegalStateException("RuntimeImpl callStaticRule has the wrong JVM signature.");
        }
        StaticRuntimeContract runtime = (StaticRuntimeContract) impl.getDeclaredConstructor().newInstance();
        if (!runtime.callStaticRule("ShiftExpression", null)) {
            throw new IllegalStateException("Interface dispatch reached the Java default method.");
        }
        System.out.println("QinJvmJavaDefaultInterfaceMetadataSmokeTestMain OK");
    }

    public interface StaticRuntimeContract {
        default boolean callStaticRule(String ruleName, Object variantKey) {
            return false;
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private ByteArrayClassLoader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
