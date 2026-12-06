package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

/**
 * Proves Object-typed dynamic byte buffers can select the unique
 * ByteArrayInputStream(byte[]) constructor and emit a checked byte[] bridge.
 */
public final class QinJvmByteArrayInputStreamObjectConstructorSmokeTestMain {
    private QinJvmByteArrayInputStreamObjectConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                "ByteArrayInputStream",
                "java.io.ByteArrayInputStream",
                List.of(new QinIrIdentifierReference("bytes")))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "ByteArrayInputStreamObjectConstructorService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "stream",
                        QinIrTypeRef.classType("java.io.ByteArrayInputStream"),
                        List.of(new QinIrParameter(
                                "bytes",
                                QinIrTypeRef.classType("java.lang.Object"),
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

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Class<?> defined = new ByteArrayClassLoader().define(
                declaration.binaryName(),
                compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("stream", Object.class).invoke(instance, (Object) new byte[] {65, 66});
        if (!(result instanceof ByteArrayInputStream stream)) {
            throw new IllegalStateException("Expected ByteArrayInputStream, got: "
                    + (result == null ? "null" : result.getClass().getName()));
        }
        if (stream.read() != 65 || stream.read() != 66) {
            throw new IllegalStateException("Unexpected ByteArrayInputStream contents");
        }
        System.out.println("QinJvmByteArrayInputStreamObjectConstructorSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
