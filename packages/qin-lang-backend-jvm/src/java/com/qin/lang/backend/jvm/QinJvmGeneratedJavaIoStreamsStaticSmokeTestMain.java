package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves generated java-sdk-js io/streams.js avoids dynamic function wrappers in byte writes.
 */
public final class QinJvmGeneratedJavaIoStreamsStaticSmokeTestMain {
    private QinJvmGeneratedJavaIoStreamsStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourceFile = Path.of("packages/qin-language/generated/java-sdk-js/io/streams.js")
                .toAbsolutePath()
                .normalize();
        QinIrProgram program = new QinFrontendLowerer()
                .lowerSource(Files.readString(sourceFile, StandardCharsets.UTF_8));
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        defineIfPresent(loader, compiled, "__QinJavaIoOutputStream");
        defineIfPresent(loader, compiled, "__QinJavaIoInputStream");
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            if ("__QinJavaIoOutputStream".equals(entry.getKey())
                    || "__QinJavaIoInputStream".equals(entry.getKey())) {
                continue;
            }
            loader.define(entry.getKey(), entry.getValue());
        }
        Class<?> outputStreamClass = loader.loadClass("__QinJavaIoByteArrayOutputStream");
        Object outputStream = outputStreamClass.getDeclaredConstructor(Object.class).newInstance((Object) null);
        outputStreamClass.getDeclaredMethod("write", Object.class, Object.class, Object.class)
                .invoke(outputStream, new Object[] {1.0d, 258.0d}, null, null);
        Object bytes = outputStreamClass.getDeclaredMethod("toByteArray").invoke(outputStream);
        java.util.List<?> values;
        if (bytes instanceof java.util.List<?> list) {
            values = list;
        } else if (bytes != null && bytes.getClass().isArray()) {
            values = java.util.Arrays.asList((Object[]) bytes);
        } else {
            values = java.util.List.of();
        }
        if (values.size() != 2
                || !(values.get(0) instanceof Number first)
                || first.intValue() != 1
                || !(values.get(1) instanceof Number second)
                || second.intValue() != 2) {
            throw new IllegalStateException("Unexpected byte stream contents: " + bytes);
        }

        Class<?> dataOutputStreamClass = loader.loadClass("__QinJavaIoDataOutputStream");
        Object booleanOutputStream = outputStreamClass.getDeclaredConstructor(Object.class).newInstance((Object) null);
        Object dataOutputStream = dataOutputStreamClass.getDeclaredConstructor(loader.loadClass("__QinJavaIoOutputStream"))
                .newInstance(booleanOutputStream);
        dataOutputStreamClass.getDeclaredMethod("writeBoolean", Object.class).invoke(dataOutputStream, Boolean.TRUE);
        dataOutputStreamClass.getDeclaredMethod("writeBoolean", Object.class).invoke(dataOutputStream, Boolean.FALSE);
        Object booleanBytes = outputStreamClass.getDeclaredMethod("toByteArray").invoke(booleanOutputStream);
        java.util.List<?> booleanValues;
        if (booleanBytes instanceof java.util.List<?> list) {
            booleanValues = list;
        } else if (booleanBytes != null && booleanBytes.getClass().isArray()) {
            booleanValues = java.util.Arrays.asList((Object[]) booleanBytes);
        } else {
            booleanValues = java.util.List.of();
        }
        if (booleanValues.size() != 2
                || !(booleanValues.get(0) instanceof Number booleanFirst)
                || booleanFirst.intValue() != 1
                || !(booleanValues.get(1) instanceof Number booleanSecond)
                || booleanSecond.intValue() != 0) {
            throw new IllegalStateException("Unexpected boolean stream contents: " + booleanBytes);
        }
        System.out.println("QinJvmGeneratedJavaIoStreamsStaticSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }

    private static void defineIfPresent(
            ByteArrayClassLoader loader,
            Map<String, byte[]> compiled,
            String binaryName) {
        byte[] bytes = compiled.get(binaryName);
        if (bytes != null) {
            loader.define(binaryName, bytes);
        }
    }
}
