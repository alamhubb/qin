package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrAssignmentExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Proves fixed property get/set on an explicit Map/Dict receiver lowers to
 * Map.get/put instead of dynamic JavaScript member access.
 */
public final class QinJvmStaticMapPropertyAccessSmokeTestMain {
    private QinJvmStaticMapPropertyAccessSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration service = new QinIrClassDeclaration(
                null,
                "StaticMapPropertyAccessService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(parameterMethod(), localObjectLiteralMethod()));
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
        Map<String, Object> node = new LinkedHashMap<>();
        Object instance = loader.loadClass(service.binaryName()).getDeclaredConstructor().newInstance();
        Object result = instance.getClass().getDeclaredMethod("ensureLoc", Map.class).invoke(instance, node);
        if (!(result instanceof Map<?, ?> loc) || !"Program".equals(loc.get("type"))) {
            throw new IllegalStateException("Unexpected static Map property result: " + result);
        }
        if (node.get("loc") != result) {
            throw new IllegalStateException("Expected Map.put to store the returned loc object: " + node);
        }
        Object localResult = instance.getClass().getDeclaredMethod("localEnsureLoc").invoke(instance);
        if (!(localResult instanceof Map<?, ?> localLoc) || !"Local".equals(localLoc.get("type"))) {
            throw new IllegalStateException("Unexpected local object literal property result: " + localResult);
        }
        System.out.println("QinJvmStaticMapPropertyAccessSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration parameterMethod() {
        List<QinIrStatement> body = List.of(
                new QinIrStatementExpression(new QinIrAssignmentExpression(
                        new QinIrPropertyAccessExpression(new QinIrIdentifierReference("node"), "loc"),
                        "=",
                        new QinIrObjectLiteral(List.of(
                                new QinIrObjectProperty("type", new QinIrStringLiteral("Program")))))),
                new QinIrReturnStatement(new QinIrPropertyAccessExpression(
                        new QinIrIdentifierReference("node"),
                        "loc")));
        return new QinIrMethodDeclaration(
                "ensureLoc",
                QinIrTypeRef.classType("java.util.Map"),
                List.of(new QinIrParameter("node", QinIrTypeRef.classType("java.util.Map"), List.of())),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static QinIrMethodDeclaration localObjectLiteralMethod() {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "node",
                        new QinIrObjectLiteral(List.of(
                                new QinIrObjectProperty("type", new QinIrStringLiteral("CallExpression")))),
                        QinIrTypeRef.classType("java.lang.Object")),
                new QinIrStatementExpression(new QinIrAssignmentExpression(
                        new QinIrPropertyAccessExpression(new QinIrIdentifierReference("node"), "loc"),
                        "=",
                        new QinIrObjectLiteral(List.of(
                                new QinIrObjectProperty("type", new QinIrStringLiteral("Local")))))),
                new QinIrReturnStatement(new QinIrPropertyAccessExpression(
                        new QinIrIdentifierReference("node"),
                        "loc")));
        return new QinIrMethodDeclaration(
                "localEnsureLoc",
                QinIrTypeRef.classType("java.util.Map"),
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
