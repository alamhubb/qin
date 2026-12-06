package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated static facade calls to java.util.Arrays.copyOf(dynamic, n)
 * use Qin's object-array bridge for List/array-like dynamic inputs.
 */
public final class QinJvmArraysCopyOfStaticFacadeSmokeTestMain {
    private QinJvmArraysCopyOfStaticFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "ArraysCopyOfStaticFacadeService",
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
        Object result = instance.getClass().getDeclaredMethod("copy", Object.class)
                .invoke(instance, List.of("a", "b", "c"));
        if (!(result instanceof Object[] values)
                || values.length != 2
                || !"a".equals(values[0])
                || !"b".equals(values[1])) {
            throw new IllegalStateException("Unexpected static Arrays.copyOf result: " + result);
        }
        System.out.println("QinJvmArraysCopyOfStaticFacadeSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration method() {
        QinIrStaticMethodCallExpression copy = new QinIrStaticMethodCallExpression(
                "__QinJavaUtilArrays",
                "java.util.Arrays",
                "copyOf",
                List.of(new QinIrIdentifierReference("items"), new QinIrNumberLiteral(2.0d)));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(copy));
        return new QinIrMethodDeclaration(
                "copy",
                QinIrTypeRef.classType("java.lang.Object[]"),
                List.of(new QinIrParameter("items", QinIrTypeRef.classType("java.lang.Object"), List.of())),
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
