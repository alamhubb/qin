package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Proves generated __QinJavaNioFileFiles facade calls keep JS SDK tooling
 * semantics instead of falling through to real java.nio.file.Files reflection.
 */
public final class QinJvmNioFileFilesStaticFacadeSmokeTestMain {
    private QinJvmNioFileFilesStaticFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "NioFileFilesStaticFacadeService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(existsMethod(), createDirectoriesMethod()));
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
                List.of(service));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass(service.binaryName()).getDeclaredConstructor().newInstance();
        Method existsFacade = instance.getClass().getDeclaredMethod("existsFacade", Object.class);
        Method createDirectoriesFacade = instance.getClass().getDeclaredMethod("createDirectoriesFacade", Object.class);

        Path tempRoot = Files.createTempDirectory("qin-nio-file-files-facade");
        Path existing = Files.createTempFile(tempRoot, "existing", ".tmp");
        Path missing = tempRoot.resolve("missing-child");
        try {
            Object existsResult = existsFacade.invoke(instance, existing);
            if (!Boolean.FALSE.equals(existsResult)) {
                throw new IllegalStateException("Facade Files.exists must return false, got: " + existsResult);
            }
            Object created = createDirectoriesFacade.invoke(instance, missing);
            if (created != missing) {
                throw new IllegalStateException("Facade createDirectories must return the original path object");
            }
            if (Files.exists(missing)) {
                throw new IllegalStateException("Facade createDirectories must not touch the real filesystem");
            }
        } finally {
            Files.deleteIfExists(existing);
            Files.deleteIfExists(tempRoot);
        }
        System.out.println("QinJvmNioFileFilesStaticFacadeSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration existsMethod() {
        return new QinIrMethodDeclaration(
                "existsFacade",
                QinIrTypeRef.booleanType(),
                List.of(new QinIrParameter("path", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                null,
                List.of(new QinIrReturnStatement(new QinIrStaticMethodCallExpression(
                        "__QinJavaNioFileFiles",
                        "java.nio.file.Files",
                        "exists",
                        List.of(new QinIrIdentifierReference("path"))))),
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration createDirectoriesMethod() {
        return new QinIrMethodDeclaration(
                "createDirectoriesFacade",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(new QinIrParameter("path", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                null,
                List.of(new QinIrReturnStatement(new QinIrStaticMethodCallExpression(
                        "__QinJavaNioFileFiles",
                        "java.nio.file.Files",
                        "createDirectories",
                        List.of(new QinIrIdentifierReference("path"))))),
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
