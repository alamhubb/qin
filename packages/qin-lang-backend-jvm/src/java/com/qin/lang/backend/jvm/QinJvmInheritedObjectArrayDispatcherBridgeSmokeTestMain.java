package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a subclass fixed-signature method overrides an inherited generated
 * TypeScript-style Object[] overload dispatcher on the JVM class path.
 */
public final class QinJvmInheritedObjectArrayDispatcherBridgeSmokeTestMain {
    private QinJvmInheritedObjectArrayDispatcherBridgeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration base = new QinIrClassDeclaration(
                null,
                "InheritedDispatcherBridgeBase",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "AssignmentExpression",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "__qin_args",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                true)),
                        List.of(),
                        new QinIrStringLiteral("base-dispatcher"))));
        QinIrClassDeclaration child = new QinIrClassDeclaration(
                null,
                "InheritedDispatcherBridgeChild",
                QinIrTypeRef.classType("InheritedDispatcherBridgeBase"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "AssignmentExpression",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "params",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of())),
                        List.of(),
                        new QinIrStringLiteral("child-fixed"))));
        QinIrClassDeclaration voidBase = new QinIrClassDeclaration(
                null,
                "InheritedVoidDispatcherBridgeBase",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "visit",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "__qin_args",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                true)),
                        List.of(),
                        null)));
        QinIrClassDeclaration voidChild = new QinIrClassDeclaration(
                null,
                "InheritedVoidDispatcherBridgeChild",
                QinIrTypeRef.classType("InheritedVoidDispatcherBridgeBase"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "visit",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "params",
                                QinIrTypeRef.classType("java.lang.Object"),
                                List.of())),
                        List.of(),
                        new QinIrStringLiteral("void-child-fixed"))));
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
                List.of(base, child, voidBase, voidChild));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> baseClass = loader.define("InheritedDispatcherBridgeBase", compiled.get("InheritedDispatcherBridgeBase"));
        Class<?> childClass = loader.define("InheritedDispatcherBridgeChild", compiled.get("InheritedDispatcherBridgeChild"));
        Class<?> voidBaseClass = loader.define(
                "InheritedVoidDispatcherBridgeBase",
                compiled.get("InheritedVoidDispatcherBridgeBase"));
        Class<?> voidChildClass = loader.define(
                "InheritedVoidDispatcherBridgeChild",
                compiled.get("InheritedVoidDispatcherBridgeChild"));
        Object childInstance = childClass.getDeclaredConstructor().newInstance();
        Object result = baseClass
                .getDeclaredMethod("AssignmentExpression", Object[].class)
                .invoke(childInstance, new Object[] { new Object[] { "params" } });
        if (!"child-fixed".equals(result)) {
            throw new IllegalStateException("Expected child fixed method through dispatcher bridge, got: " + result);
        }
        Object voidChildInstance = voidChildClass.getDeclaredConstructor().newInstance();
        Object voidResult = voidBaseClass
                .getDeclaredMethod("visit", Object[].class)
                .invoke(voidChildInstance, new Object[] { new Object[] { "params" } });
        if (voidResult != null) {
            throw new IllegalStateException("Expected void dispatcher bridge to discard child return, got: " + voidResult);
        }

        System.out.println("QinJvmInheritedObjectArrayDispatcherBridgeSmokeTestMain passed.");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
