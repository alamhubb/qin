package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Proves Qin-owned collection add helper compiles without dynamic member access.
 */
public final class QinJvmCollectionAddBuiltinSmokeTestMain {
    private QinJvmCollectionAddBuiltinSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "CollectionAddBuiltinService",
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
        Class<?> serviceClass = loader.define(service.binaryName(), compiled.get(service.binaryName()));
        Object instance = serviceClass.getDeclaredConstructor().newInstance();
        List<Object> values = new ArrayList<>();
        Object result = serviceClass.getDeclaredMethod("add", Object.class, Object.class)
                .invoke(instance, values, "ok");
        if (!Boolean.TRUE.equals(result) || values.size() != 1 || !"ok".equals(values.get(0))) {
            throw new IllegalStateException("Unexpected collection add result: " + result + " values=" + values);
        }

        System.out.println("QinJvmCollectionAddBuiltinSmokeTestMain passed.");
    }

    private static QinIrMethodDeclaration method() {
        QinIrBuiltinCallExpression add = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_collection_add__",
                List.of(new QinIrIdentifierReference("items"), new QinIrIdentifierReference("value")));
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(add));
        return new QinIrMethodDeclaration(
                "add",
                QinIrTypeRef.booleanType(),
                List.of(
                        new QinIrParameter("items", QinIrTypeRef.classType("java.lang.Object"), List.of()),
                        new QinIrParameter("value", QinIrTypeRef.classType("java.lang.Object"), List.of())),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null || bytes.length == 0) {
                throw new IllegalStateException("Missing class bytes for " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
