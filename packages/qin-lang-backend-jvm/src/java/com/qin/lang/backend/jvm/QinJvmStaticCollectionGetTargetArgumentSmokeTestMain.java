package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves collection-get expressions can be selected for a static method
 * reference parameter, with the JVM backend emitting a fixed cast.
 */
public final class QinJvmStaticCollectionGetTargetArgumentSmokeTestMain {
    private QinJvmStaticCollectionGetTargetArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration node = new QinIrClassDeclaration(
                "probe",
                "Node",
                null,
                List.of(),
                List.of(),
                List.of());
        QinIrBuiltinCallExpression collectionGet = new QinIrBuiltinCallExpression(
                "Global",
                "__qin_collection_get__",
                List.of(new QinIrIdentifierReference("nodes"), new QinIrNumberLiteral(0)));
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                "probe",
                "Owner",
                null,
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "accept",
                                QinIrTypeRef.booleanType(),
                                List.of(
                                        new QinIrParameter("node", QinIrTypeRef.classType("probe.Node"), List.of()),
                                        new QinIrParameter("seen", QinIrTypeRef.classType("java.util.Set"), List.of())),
                                List.of(),
                                new QinIrBooleanLiteral(true),
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "run",
                                QinIrTypeRef.booleanType(),
                                List.of(new QinIrParameter(
                                        "nodes",
                                        QinIrTypeRef.classType("java.util.List"),
                                        List.of())),
                                List.of(),
                                new QinIrStaticMethodCallExpression(
                                        "Owner",
                                        "probe_Owner",
                                        "accept",
                                        List.of(
                                                collectionGet,
                                                new QinIrJavaNewExpression(
                                                        "HashSet",
                                                        "java.util.HashSet",
                                                        List.of()))))));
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
                List.of(node, owner));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmStaticCollectionGetTargetArgumentSmokeTestMain.class.getClassLoader());
        Class<?> nodeClass = loader.define("probe.Node", bytes.get("probe.Node"));
        Class<?> ownerClass = loader.define("probe.Owner", bytes.get("probe.Owner"));
        Object nodeInstance = nodeClass.getConstructor().newInstance();
        Object ownerInstance = ownerClass.getConstructor().newInstance();
        Object result = ownerClass.getMethod("run", java.util.List.class).invoke(ownerInstance, List.of(nodeInstance));
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected collection-get target argument call to return true");
        }

        System.out.println("QinJvmStaticCollectionGetTargetArgumentSmokeTestMain OK");
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
