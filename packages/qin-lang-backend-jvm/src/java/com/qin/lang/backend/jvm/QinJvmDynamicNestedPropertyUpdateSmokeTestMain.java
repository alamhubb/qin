package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.ir.QinIrUpdateExpression;

import java.util.List;
import java.util.Map;

/**
 * Proves dynamic nested property updates such as this.profileCounters.laCalls++
 * lower through the standard member_get/member_set runtime boundary.
 */
public final class QinJvmDynamicNestedPropertyUpdateSmokeTestMain {
    private QinJvmDynamicNestedPropertyUpdateSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrFieldDeclaration counters = new QinIrFieldDeclaration(
                "profileCounters",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                new QinIrObjectLiteral(List.of(new QinIrObjectProperty("laCalls", new QinIrNumberLiteral(0)))));
        QinIrPropertyAccessExpression nestedTarget = new QinIrPropertyAccessExpression(
                new QinIrPropertyAccessExpression(new QinIrThisExpression(), "profileCounters"),
                "laCalls");
        List<QinIrStatement> body = List.of(
                new QinIrStatementExpression(new QinIrUpdateExpression(nestedTarget, "++", false)),
                new QinIrReturnStatement(nestedTarget));
        QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                null,
                "DynamicNestedPropertyUpdateService",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(counters),
                List.of(new QinIrMethodDeclaration(
                        "tick",
                        QinIrTypeRef.classType("java.lang.Object"),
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
        Class<?> defined = new ByteArrayClassLoader().define(declaration.binaryName(), compiled.get(declaration.binaryName()));
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("tick").invoke(instance);
        if (!(result instanceof Number number) || number.doubleValue() != 1.0d) {
            throw new IllegalStateException("Unexpected nested update result: " + result);
        }
        System.out.println("QinJvmDynamicNestedPropertyUpdateSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
