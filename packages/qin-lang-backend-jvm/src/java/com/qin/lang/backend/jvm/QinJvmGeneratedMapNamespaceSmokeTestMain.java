package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Proves generated Java-to-TypeScript declaration code can use bare Map.of()
 * and Map.copyOf(...) as a standard Java util namespace facade when compiling
 * the generated TypeScript package to JVM module classes.
 */
public final class QinJvmGeneratedMapNamespaceSmokeTestMain {
    private QinJvmGeneratedMapNamespaceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "GeneratedMapNamespaceService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "empty",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("Map"),
                                        "of",
                                        List.of())),
                        new QinIrMethodDeclaration(
                                "copy",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(new QinIrParameter(
                                        "source",
                                        QinIrTypeRef.classType("java.lang.Object"),
                                        List.of())),
                                List.of(),
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("Map"),
                                        "copyOf",
                                        List.of(new QinIrIdentifierReference("source"))))));
        QinIrProgram program = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(declaration));

        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, declaration.binaryName());
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();

        Object empty = defined.getDeclaredMethod("empty").invoke(instance);
        if (!(empty instanceof Map<?, ?> emptyMap) || !emptyMap.isEmpty()) {
            throw new IllegalStateException("Unexpected Map.of() result: " + empty);
        }

        LinkedHashMap<String, Object> source = new LinkedHashMap<>();
        source.put("answer", 42);
        Object copied = defined.getDeclaredMethod("copy", Object.class).invoke(instance, source);
        if (!(copied instanceof Map<?, ?> copiedMap)
                || copiedMap.size() != 1
                || !Integer.valueOf(42).equals(copiedMap.get("answer"))) {
            throw new IllegalStateException("Unexpected Map.copyOf(...) result: " + copied);
        }

        System.out.println("QinJvmGeneratedMapNamespaceSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
