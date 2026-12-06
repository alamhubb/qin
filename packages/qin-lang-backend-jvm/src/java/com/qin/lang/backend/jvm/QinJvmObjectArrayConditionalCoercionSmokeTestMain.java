package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves object-valued builtin results can be narrowed to Object[] without
 * sending the Java source spelling {@code java.lang.Object[]} to ClassDesc.of().
 */
public final class QinJvmObjectArrayConditionalCoercionSmokeTestMain {
    private QinJvmObjectArrayConditionalCoercionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrBuiltinCallExpression(
                "Global",
                "__qin_conditional__",
                List.of(
                        new QinIrBooleanLiteral(true),
                        new QinIrIdentifierReference("arguments"),
                        new QinIrIdentifierReference("arguments")))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ObjectArrayConditionalCoercionService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "copyArguments",
                        QinIrTypeRef.classType("java.lang.Object[]"),
                        List.of(),
                        List.of(),
                        null,
                        body,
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
                List.of(declaration));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("copyArguments").invoke(instance);
        if (!(result instanceof Object[] array)) {
            throw new IllegalStateException("Expected Object[] result, got: "
                    + (result == null ? "null" : result.getClass().getName()));
        }
        if (array.length != 0) {
            throw new IllegalStateException("Unexpected Object[] result length: " + array.length);
        }
        System.out.println("QinJvmObjectArrayConditionalCoercionSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
