package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves local static method resolution accepts boxed Boolean arguments for a
 * primitive boolean target and emits the fixed unboxing path.
 */
public final class QinJvmLocalBoxedBooleanToPrimitiveSmokeTestMain {
    private QinJvmLocalBoxedBooleanToPrimitiveSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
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
                                List.of(new QinIrParameter("value", QinIrTypeRef.booleanType(), List.of())),
                                List.of(),
                                new QinIrBooleanLiteral(true),
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "run",
                                QinIrTypeRef.booleanType(),
                                List.of(new QinIrParameter(
                                        "flag",
                                        QinIrTypeRef.classType("java.lang.Boolean"),
                                        List.of())),
                                List.of(),
                                new QinIrStaticMethodCallExpression(
                                        "Owner",
                                        "probe_Owner",
                                        "accept",
                                        List.of(new QinIrIdentifierReference("flag"))))));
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
                List.of(owner));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmLocalBoxedBooleanToPrimitiveSmokeTestMain.class.getClassLoader());
        Class<?> ownerClass = loader.define("probe.Owner", bytes.get("probe.Owner"));
        Object instance = ownerClass.getConstructor().newInstance();
        Object result = ownerClass.getMethod("run", Boolean.class).invoke(instance, Boolean.TRUE);
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected boxed Boolean to primitive boolean static call to return true");
        }

        System.out.println("QinJvmLocalBoxedBooleanToPrimitiveSmokeTestMain OK");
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
