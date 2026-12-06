package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated enum name/ordinal/toString metadata does not use dynamic member lookup.
 */
public final class QinJvmGeneratedEnumMetadataStaticSmokeTestMain {
    private QinJvmGeneratedEnumMetadataStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                const java_lang_Enum = __QinJavaLangEnum;
                class GeneratedReason extends java_lang_Enum {
                  static __qin_field_FIRST: GeneratedReason | null = __qin_init_enum_value(new GeneratedReason(), "FIRST", 0);
                  static __qin_field_SECOND: GeneratedReason | null = __qin_init_enum_value(new GeneratedReason(), "SECOND", 1);
                  constructor() {}
                }
                class GeneratedEnumMetadataProbe {
                  select(left: GeneratedReason, right: GeneratedReason): string {
                    return left.ordinal() >= right.ordinal() ? left.name() : right.toString();
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> enumClass = loader.define("GeneratedReason", compiled.get("GeneratedReason"));
        Class<?> probeClass = loader.define("GeneratedEnumMetadataProbe", compiled.get("GeneratedEnumMetadataProbe"));
        Object first = enumClass.getField("__qin_field_FIRST").get(null);
        Object second = enumClass.getField("__qin_field_SECOND").get(null);
        Object probe = probeClass.getDeclaredConstructor().newInstance();

        Object firstResult = probeClass.getMethod("select", enumClass, enumClass).invoke(probe, first, second);
        Object secondResult = probeClass.getMethod("select", enumClass, enumClass).invoke(probe, second, first);
        if (!"SECOND".equals(firstResult) || !"SECOND".equals(secondResult)) {
            throw new IllegalStateException(
                    "Unexpected generated enum metadata results: " + firstResult + ", " + secondResult);
        }

        System.out.println("QinJvmGeneratedEnumMetadataStaticSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null || bytes.length == 0) {
                throw new IllegalStateException("Missing class bytes for " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
