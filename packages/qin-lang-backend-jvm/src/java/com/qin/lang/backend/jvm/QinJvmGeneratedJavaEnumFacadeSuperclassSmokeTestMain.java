package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves generated Java enum facades that extend __QinJavaLangEnum compile as
 * Qin enum-like objects instead of illegally subclassing java.lang.Enum.
 */
public final class QinJvmGeneratedJavaEnumFacadeSuperclassSmokeTestMain {
    private QinJvmGeneratedJavaEnumFacadeSuperclassSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourceFile = Path.of("packages/qin-language/generated/qin-parser-ts/com/subhuti/error/SubhutiErrorTypes.ts")
                .toAbsolutePath()
                .normalize();
        String source = Files.readString(sourceFile, StandardCharsets.UTF_8);

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> enumClass = loader.define(
                "com_subhuti_error_SubhutiErrorTypes",
                compiled.get("com_subhuti_error_SubhutiErrorTypes"));

        Object tokenMismatch = enumClass.getDeclaredConstructor(String.class).newInstance("Token mismatch");
        Object initialized = Class.forName("com.qin.lang.runtime.JavaEsmGlobal")
                .getMethod("__qin_init_enum_value", Object.class, Object.class, Object.class)
                .invoke(null, tokenMismatch, "TOKEN_MISMATCH", 0.0d);
        if (initialized != tokenMismatch) {
            throw new IllegalStateException("Enum initializer returned a different instance");
        }
        Object description = enumClass.getMethod("getDescription").invoke(tokenMismatch);
        if (!"Token mismatch".equals(description)) {
            throw new IllegalStateException("Unexpected enum description: " + description);
        }

        System.out.println("QinJvmGeneratedJavaEnumFacadeSuperclassSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
