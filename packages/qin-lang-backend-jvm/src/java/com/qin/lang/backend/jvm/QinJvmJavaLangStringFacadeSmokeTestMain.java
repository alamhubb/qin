package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves the generated Java SDK __QinJavaLangString facade lowers to fixed JVM
 * builtins for static calls such as hashCode/isEmpty used by generated parser
 * support classes.
 */
public final class QinJvmJavaLangStringFacadeSmokeTestMain {
    private QinJvmJavaLangStringFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourceFile = Path.of("packages/qin-language/generated/qin-parser-ts/com/subhuti/struct/LexerMode.ts")
                .toAbsolutePath()
                .normalize();
        String source = Files.readString(sourceFile, StandardCharsets.UTF_8);

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> lexerModeClass = loader.define(
                "com_subhuti_struct_LexerMode",
                compiled.get("com_subhuti_struct_LexerMode"));

        Object mode = lexerModeClass.getMethod("create", String.class).invoke(null, "");
        Object isDefault = lexerModeClass.getMethod("isDefault").invoke(mode);
        if (!Boolean.TRUE.equals(isDefault)) {
            throw new IllegalStateException("Expected LexerMode.create(\"\") to be default, got " + isDefault);
        }

        System.out.println("QinJvmJavaLangStringFacadeSmokeTestMain OK");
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
