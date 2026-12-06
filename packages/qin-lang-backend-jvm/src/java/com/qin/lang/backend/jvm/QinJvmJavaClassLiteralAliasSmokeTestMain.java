package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java class literal aliases survive frontend lowering and JVM backend
 * emission as a standard declaration initializer.
 */
public final class QinJvmJavaClassLiteralAliasSmokeTestMain {
    private QinJvmJavaClassLiteralAliasSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class MessageDigestAliasRuntime {
                  static build(): MessageDigestAliasRuntime {
                    return new MessageDigestAliasRuntime()
                  }
                }

                export const MessageDigestAlias = MessageDigestAliasRuntime
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        Map<String, byte[]> compiledClasses = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        byte[] classBytes = new QinJvmClassFileBackend().compileProgram(program, "QinJavaClassLiteralAliasProbe");
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiledClasses.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Class<?> defined = loader.define("QinJavaClassLiteralAliasProbe", classBytes);
        Object value = defined.getDeclaredMethod("run").invoke(defined.getDeclaredConstructor().newInstance());
        if (!(value instanceof Class<?> classValue)
                || !"MessageDigestAliasRuntime".equals(classValue.getSimpleName())) {
            throw new IllegalStateException("Unexpected class literal alias value: " + value);
        }

        System.out.println("QinJvmJavaClassLiteralAliasSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
