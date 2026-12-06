package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrAssignmentExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMemberAccessExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated-style member and element assignment expressions lower to
 * the JVM runtime member-set boundary instead of being limited to locals.
 */
public final class QinJvmDynamicAssignmentSmokeTestMain {
    private QinJvmDynamicAssignmentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement("item", new QinIrObjectLiteral(List.of())),
                new QinIrStatementExpression(new QinIrAssignmentExpression(
                        new QinIrMemberAccessExpression("item", "name"),
                        "=",
                        new QinIrStringLiteral("qin"))),
                new QinIrStatementExpression(new QinIrAssignmentExpression(
                        new QinIrElementAccessExpression(
                                new QinIrIdentifierReference("item"),
                                new QinIrStringLiteral("kind")),
                        "=",
                        new QinIrStringLiteral("parser"))),
                new QinIrReturnStatement(new QinIrIdentifierReference("item")));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "DynamicAssignmentService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "run",
                        QinIrTypeRef.classType("java.util.Map"),
                        List.of(),
                        List.of(),
                        null,
                        body,
                        List.of(),
                        null,
                        false)));
        QinIrProgram program = programWithClasses(List.of(declaration));
        byte[] classBytes = new QinJvmDeclarationClassEmitter()
                .compileSingleClass(program, "DynamicAssignmentService");
        Class<?> defined = new ByteArrayClassLoader().define("DynamicAssignmentService", classBytes);
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("run").invoke(instance);
        if (!(result instanceof Map<?, ?> map)
                || !"qin".equals(map.get("name"))
                || !"parser".equals(map.get("kind"))) {
            throw new IllegalStateException("Unexpected dynamic assignment result: " + result);
        }

        System.out.println("QinJvmDynamicAssignmentSmokeTestMain passed.");
    }

    private static QinIrProgram programWithClasses(List<QinIrClassDeclaration> classDeclarations) {
        return new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                classDeclarations);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
