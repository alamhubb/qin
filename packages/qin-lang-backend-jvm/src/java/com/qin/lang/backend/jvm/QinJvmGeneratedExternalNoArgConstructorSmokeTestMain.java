package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a generated source class reference keeps its generated owner for a
 * no-arg constructor even when the consumer compiles without an index hit.
 */
public final class QinJvmGeneratedExternalNoArgConstructorSmokeTestMain {
    private QinJvmGeneratedExternalNoArgConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration generated = new QinIrClassDeclaration(
                null,
                "com_example_GeneratedExternal",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "__qin_constructor_com_example_GeneratedExternal_0_0",
                        QinIrTypeRef.voidType(),
                        List.of(),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)));
        QinIrClassDeclaration consumer = new QinIrClassDeclaration(
                null,
                "GeneratedExternalConsumer",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(method()));

        Map<String, byte[]> generatedBytes = new QinJvmDeclarationClassEmitter().compileAllClasses(new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(generated)));
        Map<String, byte[]> consumerBytes = new QinJvmDeclarationClassEmitter().compileAllClasses(new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(consumer)));

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define(generated.binaryName(), generatedBytes.get(generated.binaryName()));
        Class<?> consumerClass = loader.define(consumer.binaryName(), consumerBytes.get(consumer.binaryName()));
        Object instance = consumerClass.getDeclaredConstructor().newInstance();
        Object result = consumerClass.getDeclaredMethod("create").invoke(instance);
        if (result == null || !generated.binaryName().equals(result.getClass().getName())) {
            throw new IllegalStateException("Unexpected generated constructor result: " + result);
        }
        System.out.println("QinJvmGeneratedExternalNoArgConstructorSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                "com_example_GeneratedExternal",
                "com_example_GeneratedExternal",
                List.of())));
        return new QinIrMethodDeclaration(
                "create",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
