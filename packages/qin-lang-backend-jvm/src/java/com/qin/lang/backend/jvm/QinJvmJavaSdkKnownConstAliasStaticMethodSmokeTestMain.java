package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves generated @qin/java-sdk-js const exports whose names are known Java
 * SDK facades keep the source-visible alias while lowering static calls to the
 * real JVM owner. This is the MessageDigest facade shape used by Subhuti's
 * vocabulary fingerprint path.
 */
public final class QinJvmJavaSdkKnownConstAliasStaticMethodSmokeTestMain {
    private QinJvmJavaSdkKnownConstAliasStaticMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaSecurityMessageDigestRuntime {
                }

                const __QinJavaSecurityMessageDigest = __QinJavaSecurityMessageDigestRuntime

                class JavaSdkKnownConstAliasStaticMethodProbe {
                  algorithm(): string {
                    const digest = __QinJavaSecurityMessageDigest.getInstance("SHA-256")
                    return digest.getAlgorithm()
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "JavaSdkKnownConstAliasStaticMethodProbe");
        Class<?> defined = new ByteArrayClassLoader().define(
                "JavaSdkKnownConstAliasStaticMethodProbe",
                classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("algorithm").invoke(instance);
        if (!"SHA-256".equals(result)) {
            throw new IllegalStateException("Unexpected MessageDigest algorithm: " + result);
        }
        System.out.println("QinJvmJavaSdkKnownConstAliasStaticMethodSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
