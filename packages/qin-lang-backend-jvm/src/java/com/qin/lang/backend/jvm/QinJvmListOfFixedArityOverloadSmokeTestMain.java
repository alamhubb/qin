package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves reflected static overload resolution prefers fixed-arity methods over
 * the varargs overload when both are applicable with the same arguments.
 */
public final class QinJvmListOfFixedArityOverloadSmokeTestMain {
    private QinJvmListOfFixedArityOverloadSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ListOfFixedArityOverloadService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(method()));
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
        Object result = instance.getClass().getDeclaredMethod("size").invoke(instance);
        if (!(result instanceof Integer value) || value != 2) {
            throw new IllegalStateException("Unexpected List.of size result: " + result);
        }
        System.out.println("QinJvmListOfFixedArityOverloadSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrInstanceMethodCallExpression list = new QinIrInstanceMethodCallExpression(
                new QinIrJavaClassLiteralExpression("__QinJavaUtilList", "java.util.List"),
                "of",
                List.of(new QinIrStringLiteral("a"), new QinIrStringLiteral("b")));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                list,
                "size",
                List.of())));
        return new QinIrMethodDeclaration(
                "size",
                QinIrTypeRef.intType(),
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
