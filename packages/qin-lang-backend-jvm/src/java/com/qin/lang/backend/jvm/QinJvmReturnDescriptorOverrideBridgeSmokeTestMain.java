package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a generated subclass that narrows an inherited TS/JS-style `any`
 * method to a primitive JVM return still overrides calls compiled against the
 * inherited Object-return descriptor.
 */
public final class QinJvmReturnDescriptorOverrideBridgeSmokeTestMain {
    private QinJvmReturnDescriptorOverrideBridgeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration base = new QinIrClassDeclaration(
                null,
                "ReturnDescriptorBridgeBase",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "canStart",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        new QinIrStringLiteral("base-stub"))));
        QinIrClassDeclaration middle = new QinIrClassDeclaration(
                null,
                "ReturnDescriptorBridgeMiddle",
                QinIrTypeRef.classType("ReturnDescriptorBridgeBase"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "callCanStart",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        new QinIrInstanceMethodCallExpression(
                                new QinIrThisExpression(),
                                "canStart",
                                List.of()))));
        QinIrClassDeclaration child = new QinIrClassDeclaration(
                null,
                "ReturnDescriptorBridgeChild",
                QinIrTypeRef.classType("ReturnDescriptorBridgeMiddle"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "canStart",
                        QinIrTypeRef.booleanType(),
                        List.of(),
                        List.of(),
                        new QinIrBooleanLiteral(true))));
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
                List.of(base, middle, child));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("ReturnDescriptorBridgeBase", compiled.get("ReturnDescriptorBridgeBase"));
        Class<?> middleClass = loader.define("ReturnDescriptorBridgeMiddle", compiled.get("ReturnDescriptorBridgeMiddle"));
        Class<?> childClass = loader.define("ReturnDescriptorBridgeChild", compiled.get("ReturnDescriptorBridgeChild"));
        Object childInstance = childClass.getDeclaredConstructor().newInstance();
        Object result = middleClass.getDeclaredMethod("callCanStart").invoke(childInstance);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected bridge override to return Boolean.TRUE, got " + result);
        }

        System.out.println("QinJvmReturnDescriptorOverrideBridgeSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
