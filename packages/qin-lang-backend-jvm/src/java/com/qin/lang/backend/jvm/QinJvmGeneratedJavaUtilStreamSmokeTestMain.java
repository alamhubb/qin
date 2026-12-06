package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;

/**
 * Proves generated java-sdk-js util/stream.js compiles on the JVM backend and
 * its constructor can consume an array source via Array.from.
 */
public final class QinJvmGeneratedJavaUtilStreamSmokeTestMain {
    private QinJvmGeneratedJavaUtilStreamSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourceFile = Path.of("packages/qin-language/generated/java-sdk-js/util/stream.js").toAbsolutePath().normalize();
        String source = Files.readString(sourceFile, StandardCharsets.UTF_8);
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Class<?> streamClass = loader.loadClass("__QinJavaUtilStream");
        Object stream = streamClass.getDeclaredConstructor(Object.class).newInstance((Object) new Object[] {"a", "b"});
        Object values = streamClass.getDeclaredMethod("toArray").invoke(stream);
        int size;
        if (values == null) {
            throw new IllegalStateException("Expected non-null toArray() result");
        } else if (values instanceof Collection<?> collection) {
            size = collection.size();
        } else if (values.getClass().isArray()) {
            size = Array.getLength(values);
        } else {
            throw new IllegalStateException("Unexpected toArray() result type: " + values.getClass().getName());
        }
        if (size != 2) {
            throw new IllegalStateException("Unexpected stream size: " + size);
        }

        System.out.println("QinJvmGeneratedJavaUtilStreamSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
