package com.qin.lang.pipeline.cfa;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.ir.QinIrAnnotation;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public final class QinCfaGeneratedLocalOwnerReferenceSmokeTestMain {
    private QinCfaGeneratedLocalOwnerReferenceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String originalOwner = "com.example.Owner";
        String originalInner = "com.example.Owner$Inner";
        QinIrClassDeclaration inner = new QinIrClassDeclaration(
                null,
                "com_example_Owner$Inner",
                null,
                List.of(),
                List.of(),
                List.of());
        QinIrTypeRef originalInnerType = QinIrTypeRef.classType(originalInner);
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                null,
                "com_example_Owner",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "make",
                        originalInnerType,
                        List.of(),
                        List.<QinIrAnnotation>of(),
                        new QinIrJavaNewExpression("Owner.Inner", originalInner, List.of()),
                        null,
                        true),
                        new QinIrMethodDeclaration(
                                "accept",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter("inner", originalInnerType, List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrStringLiteral("ok"),
                                null,
                                true)),
                List.of());
        Map<String, QinIrClassDeclaration> declarationIndex = Map.of(
                owner.binaryName(), owner,
                inner.binaryName(), inner);
        Map<String, byte[]> declarationBytes = new QinJvmDeclarationClassEmitter().compileAllClasses(
                new QinIrProgram(
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of(owner, inner)),
                declarationIndex);

        QinCfaProgram program = new QinCfaProgram(
                List.of(new QinCfaProgram.ConstDeclaration(
                        "inner",
                        new QinCfaProgram.StaticMethodCallExpression(
                                "Owner",
                                originalOwner,
                                "make",
                                List.of()))),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "Owner",
                        originalOwner,
                        "accept",
                        List.of(new QinCfaProgram.IdentifierReference("inner"))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaGeneratedLocalOwnerReferenceSmokeGenerated";
        byte[] moduleBytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName, declarationIndex);

        Loader loader = new Loader(QinCfaGeneratedLocalOwnerReferenceSmokeTestMain.class.getClassLoader());
        Class<?> innerClass = loader.define(inner.binaryName(), declarationBytes.get(inner.binaryName()));
        Class<?> ownerClass = loader.define(owner.binaryName(), declarationBytes.get(owner.binaryName()));
        Object localInner = ownerClass.getMethod("make").invoke(null);
        if (localInner == null || localInner.getClass() != innerClass) {
            throw new AssertionError("expected generated-local inner class, got "
                    + (localInner == null ? null : localInner.getClass().getName()));
        }
        Method accept = ownerClass.getMethod("accept", innerClass);
        Object directResult = accept.invoke(null, localInner);
        if (!"ok".equals(directResult)) {
            throw new AssertionError("expected direct generated static result ok, got " + directResult);
        }
        Class<?> generatedClass = loader.define(generatedName, moduleBytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!"ok".equals(result)) {
            throw new AssertionError("expected CFA generated static result ok, got " + result);
        }
        System.out.println("QinCfaGeneratedLocalOwnerReferenceSmokeTestMain OK");
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
