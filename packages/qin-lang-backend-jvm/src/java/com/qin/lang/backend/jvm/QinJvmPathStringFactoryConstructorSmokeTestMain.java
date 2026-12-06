package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Proves Path construction in generated Java SDK facades lowers to
 * Path.of(String, String...) instead of trying to instantiate the Path
 * interface.
 */
public final class QinJvmPathStringFactoryConstructorSmokeTestMain {
    private QinJvmPathStringFactoryConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrJavaNewExpression(
                "Path",
                "java.nio.file.Path",
                List.of(new QinIrStringLiteral("alpha/beta")))));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "PathStringFactoryConstructorService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "path",
                        QinIrTypeRef.classType("java.nio.file.Path"),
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
        Class<?> defined = new ByteArrayClassLoader().define(
                declaration.binaryName(),
                compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("path").invoke(instance);
        if (!(result instanceof Path path) || !path.toString().contains("alpha")) {
            throw new IllegalStateException("Unexpected Path factory result: " + result);
        }
        System.out.println("QinJvmPathStringFactoryConstructorSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
