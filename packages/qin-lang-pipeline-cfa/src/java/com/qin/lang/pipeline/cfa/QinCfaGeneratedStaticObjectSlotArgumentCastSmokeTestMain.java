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

import java.util.List;
import java.util.Map;

public final class QinCfaGeneratedStaticObjectSlotArgumentCastSmokeTestMain {
    private QinCfaGeneratedStaticObjectSlotArgumentCastSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String packageName = "com.qin.lang.pipeline.cfa";
        QinIrClassDeclaration meta = new QinIrClassDeclaration(
                packageName,
                "QinCfaGeneratedStaticObjectSlotArgumentCastSmokeOwner$Meta",
                null,
                List.of(),
                List.of(),
                List.of());
        QinIrTypeRef metaType = QinIrTypeRef.classType(meta.binaryName());
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                packageName,
                "QinCfaGeneratedStaticObjectSlotArgumentCastSmokeOwner",
                null,
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "make",
                        metaType,
                        List.of(),
                        List.<QinIrAnnotation>of(),
                        new QinIrJavaNewExpression(
                                "QinCfaGeneratedStaticObjectSlotArgumentCastSmokeOwner$Meta",
                                meta.binaryName(),
                                List.of()),
                        null,
                        true),
                        new QinIrMethodDeclaration(
                                "accept",
                                QinIrTypeRef.stringType(),
                                List.of(new QinIrParameter("metadata", metaType, List.of())),
                                List.<QinIrAnnotation>of(),
                                new QinIrStringLiteral("ok"),
                                null,
                                true)),
                List.of());
        Map<String, QinIrClassDeclaration> declarationIndex = Map.of(
                owner.binaryName(), owner,
                meta.binaryName(), meta);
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
                        List.of(owner, meta)),
                declarationIndex);

        QinCfaProgram program = new QinCfaProgram(
                List.of(new QinCfaProgram.ConstDeclaration(
                        "metadata",
                        new QinCfaProgram.StaticMethodCallExpression(
                                "QinCfaGeneratedStaticObjectSlotArgumentCastSmokeOwner",
                                owner.binaryName(),
                                "make",
                                List.of()))),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "QinCfaGeneratedStaticObjectSlotArgumentCastSmokeOwner",
                        owner.binaryName(),
                        "accept",
                        List.of(new QinCfaProgram.IdentifierReference("metadata"))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = packageName + ".QinCfaGeneratedStaticObjectSlotArgumentCastSmokeGenerated";
        byte[] moduleBytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName, declarationIndex);

        Loader loader = new Loader(QinCfaGeneratedStaticObjectSlotArgumentCastSmokeTestMain.class.getClassLoader());
        loader.define(meta.binaryName(), declarationBytes.get(meta.binaryName()));
        loader.define(owner.binaryName(), declarationBytes.get(owner.binaryName()));
        Class<?> generatedClass = loader.define(generatedName, moduleBytes);
        Object result = generatedClass.getMethod("run").invoke(null);
        if (!"ok".equals(result)) {
            throw new AssertionError("expected generated static call result ok, got " + result);
        }
        System.out.println("QinCfaGeneratedStaticObjectSlotArgumentCastSmokeTestMain OK");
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
