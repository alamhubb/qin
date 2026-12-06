package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Proves omitted reflected Java varargs emit the declared varargs array type,
 * e.g. LinkOption[] for Files.exists(Path, LinkOption...), not Object[].
 */
public final class QinJvmFilesExistsVarargsArrayTypeSmokeTestMain {
    private QinJvmFilesExistsVarargsArrayTypeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "FilesExistsVarargsArrayTypeService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "exists",
                        QinIrTypeRef.booleanType(),
                        List.of(new QinIrParameter(
                                "path",
                                QinIrTypeRef.classType("java.nio.file.Path"),
                                List.of())),
                        List.of(),
                        null,
                        List.of(new QinIrReturnStatement(new QinIrStaticMethodCallExpression(
                                "Files",
                                "java.nio.file.Files",
                                "exists",
                                List.of(new QinIrIdentifierReference("path"))))),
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
        Path tempFile = Files.createTempFile("qin-files-exists-varargs", ".tmp");
        try {
            Object result = defined.getDeclaredMethod("exists", Path.class).invoke(instance, tempFile);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Expected Files.exists(tempFile) to be true, got: " + result);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
        System.out.println("QinJvmFilesExistsVarargsArrayTypeSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
