package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a real null literal can select a local static method whose target
 * parameter is a reference type such as String.
 */
public final class QinJvmStaticNullReferenceArgumentSmokeTestMain {
    private QinJvmStaticNullReferenceArgumentSmokeTestMain() {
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
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter("value", QinIrTypeRef.stringType(), List.of())),
                                List.of(),
                                new QinIrStringLiteral("ok"),
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "run",
                                QinIrTypeRef.stringType(),
                                List.of(),
                                List.of(),
                                new QinIrStaticMethodCallExpression(
                                        "Owner",
                                        "probe_Owner",
                                        "accept",
                                        List.of(new QinIrNullLiteral())))));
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
        Loader loader = new Loader(QinJvmStaticNullReferenceArgumentSmokeTestMain.class.getClassLoader());
        Class<?> ownerClass = loader.define("probe.Owner", bytes.get("probe.Owner"));
        Object instance = ownerClass.getConstructor().newInstance();
        Object result = ownerClass.getMethod("run").invoke(instance);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected static null reference argument call to return ok, got " + result);
        }

        System.out.println("QinJvmStaticNullReferenceArgumentSmokeTestMain OK");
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
