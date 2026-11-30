package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/** Exercises imported Java class values through source lowering and JVM execution. */
public final class QinJvmImportedJavaStaticFieldSmokeTestMain {
    private QinJvmImportedJavaStaticFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        assertMethod("""
                import { BigInteger } from "java:java.math";
                import { StandardCharsets as Charsets } from "java:java.nio.charset";

                class ImportedStaticFields {
                    value(): string {
                        const zero: BigInteger = BigInteger.ZERO;
                        return zero.add(BigInteger.ONE).toString() + Charsets.UTF_8.name();
                    }
                }
                """, "ImportedStaticFields", "1UTF-8");
        assertMethod("""
                import { BigInteger } from "java:java.math";

                class LocalShadow {
                    value(): string {
                        const BigInteger = { ZERO: "local" };
                        return BigInteger.ZERO;
                    }
                }
                """, "LocalShadow", "local");
        assertMethod("""
                import { BigInteger } from "java:java.math";

                class BigInteger {
                    static ZERO: string = "declaration";
                }

                class DeclarationShadow {
                    value(): string {
                        return BigInteger.ZERO;
                    }
                }
                """, "DeclarationShadow", "declaration");
        System.out.println("QinJvmImportedJavaStaticFieldSmokeTestMain OK");
    }

    private static void assertMethod(String source, String binaryName, String expected) throws Exception {
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ClassLoader loader = new ClassLoader(QinJvmImportedJavaStaticFieldSmokeTestMain.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                byte[] bytes = compiled.get(name);
                if (bytes == null) {
                    throw new ClassNotFoundException(name);
                }
                return defineClass(name, bytes, 0, bytes.length);
            }
        };
        Object instance = loader.loadClass(binaryName).getDeclaredConstructor().newInstance();
        Object actual = instance.getClass().getDeclaredMethod("value").invoke(instance);
        if (!expected.equals(actual)) {
            throw new IllegalStateException(binaryName + " returned " + actual + ", expected " + expected);
        }
    }
}
