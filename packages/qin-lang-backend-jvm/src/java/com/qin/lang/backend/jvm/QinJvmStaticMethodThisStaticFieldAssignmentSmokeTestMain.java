package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrAssignmentExpression;
import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrPropertyAccessExpression;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves TS-style static methods can assign static fields through this.field
 * without emitting instance local access in a static JVM method.
 */
public final class QinJvmStaticMethodThisStaticFieldAssignmentSmokeTestMain {
    private QinJvmStaticMethodThisStaticFieldAssignmentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration store = new QinIrClassDeclaration(
                null,
                "RuntimeStoreStaticAssignmentSmoke",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(
                        new QinIrFieldDeclaration(
                                "_runtimeMap",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of(),
                                new QinIrStringLiteral("seed"),
                                true),
                        new QinIrFieldDeclaration(
                                "_isVite",
                                QinIrTypeRef.booleanType(),
                                List.of(),
                                new QinIrBooleanLiteral(true),
                                true)),
                List.of(new QinIrMethodDeclaration(
                        "reset",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        new QinIrNullLiteral(),
                        List.of(
                                assignment("_runtimeMap", new QinIrNullLiteral()),
                                assignment("_isVite", new QinIrBooleanLiteral(false))),
                        List.of(),
                        null,
                        true)));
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
                List.of(store));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Class<?> storeClass = loader.loadClass(store.binaryName());
        storeClass.getDeclaredMethod("reset").invoke(null);
        Object runtimeMap = storeClass.getDeclaredField("_runtimeMap").get(null);
        Object isVite = storeClass.getDeclaredField("_isVite").get(null);
        if (runtimeMap != null || !Boolean.FALSE.equals(isVite)) {
            throw new IllegalStateException(
                    "Unexpected static reset values: runtimeMap=" + runtimeMap + " isVite=" + isVite);
        }
        System.out.println("QinJvmStaticMethodThisStaticFieldAssignmentSmokeTestMain OK");
    }

    private static QinIrStatement assignment(String fieldName, com.qin.lang.ir.QinIrExpression value) {
        return new QinIrStatementExpression(new QinIrAssignmentExpression(
                new QinIrPropertyAccessExpression(new QinIrThisExpression(), fieldName),
                "=",
                value));
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
