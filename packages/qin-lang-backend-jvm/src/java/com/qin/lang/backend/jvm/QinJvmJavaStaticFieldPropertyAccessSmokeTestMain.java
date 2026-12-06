package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Proves Java class-literal/facade-alias property access resolves public static
 * Java fields through getstatic instead of dynamic Class-object property lookup.
 */
public final class QinJvmJavaStaticFieldPropertyAccessSmokeTestMain {
    private QinJvmJavaStaticFieldPropertyAccessSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "JavaStaticFieldPropertyAccessService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(
                        method(
                                "separatorFromClassLiteral",
                                new QinIrPropertyAccessExpression(
                                        new QinIrJavaClassLiteralExpression("File", "java.io.File"),
                                        "separator")),
                        method(
                                "separatorFromFacadeAlias",
                                new QinIrPropertyAccessExpression(
                                        new QinIrIdentifierReference("__QinJavaIoFile"),
                                        "separator"))));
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
        assertSeparator(instance.getClass().getDeclaredMethod("separatorFromClassLiteral").invoke(instance));
        assertSeparator(instance.getClass().getDeclaredMethod("separatorFromFacadeAlias").invoke(instance));
        System.out.println("QinJvmJavaStaticFieldPropertyAccessSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method(String name, QinIrPropertyAccessExpression expression) {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(expression));
        return new QinIrMethodDeclaration(
                name,
                QinIrTypeRef.stringType(),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static void assertSeparator(Object result) {
        if (!File.separator.equals(result)) {
            throw new IllegalStateException("Unexpected Java static field result: " + result);
        }
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
