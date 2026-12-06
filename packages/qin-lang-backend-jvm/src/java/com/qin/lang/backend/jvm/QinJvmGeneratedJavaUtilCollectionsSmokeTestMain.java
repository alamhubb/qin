package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinJvmGeneratedJavaUtilCollectionsSmokeTestMain {
    private QinJvmGeneratedJavaUtilCollectionsSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourceFile = Path.of("packages/qin-language/generated/java-sdk-js/util/collections.js")
                .toAbsolutePath()
                .normalize();
        String source = Files.readString(sourceFile, StandardCharsets.UTF_8);
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }

        Class<?> arrayListClass = loader.loadClass("__QinJavaUtilArrayList");
        Constructor<?> constructor = arrayListClass.getDeclaredConstructor(Object.class);
        Object list = constructor.newInstance((Object) new Object[] {"alpha", "beta", "gamma"});
        Object size = arrayListClass.getDeclaredMethod("size").invoke(list);
        Object second = arrayListClass.getDeclaredMethod("get", Object.class).invoke(list, 1);
        Object index = arrayListClass.getDeclaredMethod("indexOf", Object.class).invoke(list, "beta");
        if (!(index instanceof Number number) || number.intValue() != 1) {
            throw new IllegalStateException("Expected ArrayList.indexOf(\"beta\") == 1, got: "
                    + index + " (size=" + size + ", second=" + second + ")");
        }
        Object missing = arrayListClass.getDeclaredMethod("indexOf", Object.class).invoke(list, "missing");
        if (!(missing instanceof Number missingNumber) || missingNumber.intValue() != -1) {
            throw new IllegalStateException("Expected ArrayList.indexOf(\"missing\") == -1, got: " + missing);
        }

        System.out.println("QinJvmGeneratedJavaUtilCollectionsSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
