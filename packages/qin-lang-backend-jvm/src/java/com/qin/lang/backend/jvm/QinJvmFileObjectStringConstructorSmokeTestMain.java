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

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Proves Object-typed path values can select the unique String constructor
 * candidate without enabling broad Object-to-reference constructor matching.
 */
public final class QinJvmFileObjectStringConstructorSmokeTestMain {
    private QinJvmFileObjectStringConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                "File",
                "java.io.File",
                List.of(new QinIrIdentifierReference("path")))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "FileObjectStringConstructorService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "file",
                        QinIrTypeRef.classType("java.io.File"),
                        List.of(new QinIrParameter(
                                "path",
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
        Object result = defined.getDeclaredMethod("file", Object.class).invoke(instance, "alpha/beta");
        if (!(result instanceof File file) || !file.getPath().contains("alpha")) {
            throw new IllegalStateException("Unexpected File constructor result: " + result);
        }
        System.out.println("QinJvmFileObjectStringConstructorSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
