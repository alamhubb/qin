package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;
import java.util.Map;

/**
 * Proves generated Java hash/equality helper calls lower to native JVM helpers
 * on declaration classes instead of routing through interpreted global JS calls.
 */
public final class QinJvmGeneratedJavaHashBuiltinNativeSmokeTestMain {
    private QinJvmGeneratedJavaHashBuiltinNativeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedHashParams {
                  __qin_field_enabled: boolean | null = null as any;
                  __qin_field_name: string | null = null as any;

                  constructor(enabled: boolean, name: string) {
                    this.__qin_field_enabled = enabled
                    this.__qin_field_name = name
                  }

                  equals(other): boolean {
                    if (this === other) return true;
                    if (!__qin_instanceof__(other, GeneratedHashParams)) return false;
                    return __qin_java_values_equal__(this.__qin_field_enabled, other.__qin_field_enabled)
                      && __qin_java_values_equal__(this.__qin_field_name, other.__qin_field_name);
                  }

                  hashCode(): any {
                    let result = 1;
                    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_enabled);
                    result = result * 31 + __qin_java_value_hash_code__(this.__qin_field_name);
                    return result;
                  }
                }

                class GeneratedJavaHashBuiltinNativeProbe {
                  testHash(): any {
                    const params = new GeneratedHashParams(true, "token")
                    return __qin_java_value_hash_code__(params)
                  }

                  testKey(): any {
                    const params = new GeneratedHashParams(true, "token")
                    return __qin_java_hash_key__(params)
                  }

                  testEqual(): boolean {
                    const left = new GeneratedHashParams(true, "token")
                    const right = new GeneratedHashParams(true, "token")
                    return __qin_java_hash_key_equals__(left, right)
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> defined = loader.loadClass("GeneratedJavaHashBuiltinNativeProbe");
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object hash = defined.getDeclaredMethod("testHash").invoke(instance);
        Object key = defined.getDeclaredMethod("testKey").invoke(instance);
        Object equal = defined.getDeclaredMethod("testEqual").invoke(instance);
        if (!(hash instanceof Number number) || number.intValue() == System.identityHashCode(instance)) {
            throw new IllegalStateException("Expected generated structural hash, got: " + hash);
        }
        String expectedKey = "hash:" + hash;
        if (!expectedKey.equals(key)) {
            throw new IllegalStateException("Expected native hash key " + expectedKey + ", got: " + key);
        }
        if (!Boolean.TRUE.equals(equal)) {
            throw new IllegalStateException("Expected generated params equality, got: " + equal);
        }
        System.out.println("QinJvmGeneratedJavaHashBuiltinNativeSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
