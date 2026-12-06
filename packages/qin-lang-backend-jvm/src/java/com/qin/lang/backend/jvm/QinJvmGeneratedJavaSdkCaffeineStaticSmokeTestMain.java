package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Proves the generated Caffeine java-sdk-js facade keeps private helper classes in the JVM declaration set.
 */
public final class QinJvmGeneratedJavaSdkCaffeineStaticSmokeTestMain {
    private QinJvmGeneratedJavaSdkCaffeineStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourceFile = Path.of("packages/qin-language/generated/java-sdk-js/cache/caffeine.js")
                .toAbsolutePath()
                .normalize();
        String source = Files.readString(sourceFile, StandardCharsets.UTF_8);
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        List<String> declarationNames = program.classDeclarations().stream()
                .map(declaration -> declaration.binaryName())
                .toList();
        if (!declarationNames.contains("__QinCaffeineRemovalCauseValue")) {
            throw new IllegalStateException("Lowerer did not keep __QinCaffeineRemovalCauseValue: " + declarationNames);
        }
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (!compiled.containsKey("__QinCaffeineRemovalCauseValue")) {
            throw new IllegalStateException("Missing __QinCaffeineRemovalCauseValue JVM class: " + compiled.keySet());
        }

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Class<?> removalCauseClass = loader.loadClass("__QinCaffeineRemovalCause");
        Object size = removalCauseClass.getMethod("SIZE").invoke(null);
        Object evicted = size.getClass().getMethod("wasEvicted").invoke(size);
        if (!Boolean.TRUE.equals(evicted)) {
            throw new IllegalStateException("Expected SIZE.wasEvicted() == true, got " + evicted);
        }

        System.out.println("QinJvmGeneratedJavaSdkCaffeineStaticSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        Class<?> define(String name, byte[] bytecode) {
            return defineClass(name, bytecode, 0, bytecode.length);
        }
    }
}
