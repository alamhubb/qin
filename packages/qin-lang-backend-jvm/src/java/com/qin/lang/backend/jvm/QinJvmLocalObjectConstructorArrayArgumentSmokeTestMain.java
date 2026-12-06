package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated/local facade constructors with an Object parameter can
 * consume a statically known Object[] argument without falling through to a
 * reflected Java owner.
 */
public final class QinJvmLocalObjectConstructorArrayArgumentSmokeTestMain {
    private QinJvmLocalObjectConstructorArrayArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration facadeDeclaration = new QinIrClassDeclaration(
                null,
                "__QinLocalObjectConstructorArrayFacade",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "source",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of())),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)));

        QinIrClassDeclaration primitiveFacadeDeclaration = new QinIrClassDeclaration(
                null,
                "__QinLocalObjectConstructorPrimitiveFacade",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(
                                new QinIrParameter(
                                        "present",
                                        QinIrTypeRef.classType("java.lang.Object"),
                                        List.of()),
                                new QinIrParameter(
                                        "value",
                                        QinIrTypeRef.classType("java.lang.Object"),
                                        List.of())),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        null,
                        false)));

        List<QinIrStatement> arrayBody = List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                "__QinLocalObjectConstructorArrayFacade",
                "__QinLocalObjectConstructorArrayFacade",
                List.of(new QinIrArrayLiteral(List.of(
                        new QinIrStringLiteral("a"),
                        new QinIrStringLiteral("b")))))));
        List<QinIrStatement> primitiveBody = List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                "__QinLocalObjectConstructorPrimitiveFacade",
                "__QinLocalObjectConstructorPrimitiveFacade",
                List.of(new QinIrBooleanLiteral(true), new QinIrNumberLiteral(1)))));
        QinIrClassDeclaration serviceDeclaration = new QinIrClassDeclaration(
                null,
                "LocalObjectConstructorArrayArgumentService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "create",
                        QinIrTypeRef.classType("__QinLocalObjectConstructorArrayFacade"),
                        List.of(),
                        List.of(),
                        null,
                        arrayBody,
                        List.of(),
                        null,
                        false),
                        new QinIrMethodDeclaration(
                        "createPrimitive",
                        QinIrTypeRef.classType("__QinLocalObjectConstructorPrimitiveFacade"),
                        List.of(),
                        List.of(),
                        null,
                        primitiveBody,
                        List.of(),
                        null,
                        false)));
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
                List.of(facadeDeclaration, primitiveFacadeDeclaration, serviceDeclaration));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object service = loader.loadClass(serviceDeclaration.binaryName()).getDeclaredConstructor().newInstance();
        Object result = service.getClass().getDeclaredMethod("create").invoke(service);
        if (result == null || !facadeDeclaration.binaryName().equals(result.getClass().getName())) {
            throw new IllegalStateException("Unexpected local facade constructor result: "
                    + (result == null ? "null" : result.getClass().getName()));
        }
        Object primitiveResult = service.getClass().getDeclaredMethod("createPrimitive").invoke(service);
        if (primitiveResult == null
                || !primitiveFacadeDeclaration.binaryName().equals(primitiveResult.getClass().getName())) {
            throw new IllegalStateException("Unexpected local primitive facade constructor result: "
                    + (primitiveResult == null ? "null" : primitiveResult.getClass().getName()));
        }
        System.out.println("QinJvmLocalObjectConstructorArrayArgumentSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
