package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;

import java.util.List;

/**
 * Proves generated-style Object[] slice lowering keeps array semantics instead of
 * being misinferred as string semantics.
 */
public final class QinJvmObjectArraySliceSmokeTestMain {
    private QinJvmObjectArraySliceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(
                new QinIrInstanceMethodCallExpression(
                        new QinIrIdentifierReference("items"),
                        "slice",
                        List.of(new QinIrNumberLiteral(1)))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ObjectArraySliceService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "sliceTail",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "items",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of())),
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

        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, declaration.binaryName());
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("sliceTail", Object[].class)
                .invoke(instance, (Object) new Object[]{"a", "b", "c"});
        if (!(result instanceof List<?> list)) {
            throw new IllegalStateException("Expected sliceTail to return a List, got: "
                    + (result == null ? "null" : result.getClass().getName()));
        }
        if (!List.of("b", "c").equals(list)) {
            throw new IllegalStateException("Unexpected Object[] slice result: " + list);
        }

        System.out.println("QinJvmObjectArraySliceSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
