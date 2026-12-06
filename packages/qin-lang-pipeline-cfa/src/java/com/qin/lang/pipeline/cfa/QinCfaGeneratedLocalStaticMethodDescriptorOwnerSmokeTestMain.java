package com.qin.lang.pipeline.cfa;

import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;
import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;

import java.util.List;
import java.util.Map;

public final class QinCfaGeneratedLocalStaticMethodDescriptorOwnerSmokeTestMain {
    private static final String LOCAL_POSITION = "com_subhuti_struct_SubhutiPosition";
    private static final String LOCAL_LOCATION = "com_subhuti_struct_SubhutiSourceLocation";
    private static final String NATIVE_POSITION = "com.subhuti.struct.SubhutiPosition";
    private static final String NATIVE_LOCATION = "com.subhuti.struct.SubhutiSourceLocation";

    private QinCfaGeneratedLocalStaticMethodDescriptorOwnerSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration externalLocation = new QinIrClassDeclaration(
                "com.subhuti.struct",
                "SubhutiSourceLocation",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of());
        QinIrClassDeclaration simpleExternalLocation = new QinIrClassDeclaration(
                null,
                "SubhutiSourceLocation",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of());
        Map<String, QinIrClassDeclaration> declarationIndex = Map.of(
                LOCAL_POSITION,
                localPosition(),
                LOCAL_LOCATION,
                localLocation(),
                NATIVE_LOCATION,
                externalLocation,
                "SubhutiSourceLocation",
                simpleExternalLocation);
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
                        List.of(localPosition(), localLocation())),
                declarationIndex);

        QinCfaProgram program = new QinCfaProgram(
                List.of(
                        new QinCfaProgram.ConstDeclaration(
                                "start",
                                new QinCfaProgram.JavaNewExpression("SubhutiPosition", LOCAL_POSITION, List.of())),
                        new QinCfaProgram.ConstDeclaration(
                                "end",
                                new QinCfaProgram.JavaNewExpression("SubhutiPosition", LOCAL_POSITION, List.of()))),
                List.of(new QinCfaProgram.ExpressionStatement(new QinCfaProgram.StaticMethodCallExpression(
                        "SubhutiSourceLocation",
                        "SubhutiSourceLocation",
                        "of",
                        List.of(
                                new QinCfaProgram.IdentifierReference("start"),
                                new QinCfaProgram.IdentifierReference("end"))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
        String generatedName = "com.qin.lang.pipeline.cfa.QinCfaGeneratedLocalStaticDescriptorSmokeGenerated";
        byte[] moduleBytes = new QinCfaJvmClassFileBackend().compileProgram(program, generatedName, declarationIndex);

        Loader loader = new Loader(QinCfaGeneratedLocalStaticMethodDescriptorOwnerSmokeTestMain.class.getClassLoader());
        Class<?> positionClass = loader.define(LOCAL_POSITION, declarationBytes.get(LOCAL_POSITION));
        Class<?> locationClass = loader.define(LOCAL_LOCATION, declarationBytes.get(LOCAL_LOCATION));
        Class<?> moduleClass = loader.define(generatedName, moduleBytes);
        Object result = moduleClass.getMethod("run").invoke(null);
        if (!locationClass.isInstance(result)) {
            throw new AssertionError("expected generated-local source location, got "
                    + (result == null ? null : result.getClass().getName())
                    + "; positionClass="
                    + positionClass.getName());
        }
        System.out.println("QinCfaGeneratedLocalStaticMethodDescriptorOwnerSmokeTestMain OK");
    }

    private static QinIrClassDeclaration localPosition() {
        return new QinIrClassDeclaration(
                null,
                LOCAL_POSITION,
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of());
    }

    private static QinIrClassDeclaration localLocation() {
        QinIrMethodDeclaration ofMethod = new QinIrMethodDeclaration(
                "of",
                QinIrTypeRef.classType(LOCAL_LOCATION),
                List.of(
                        new QinIrParameter("start", QinIrTypeRef.classType(NATIVE_POSITION), List.of()),
                        new QinIrParameter("end", QinIrTypeRef.classType(NATIVE_POSITION), List.of())),
                List.of(),
                new QinIrJavaNewExpression(LOCAL_LOCATION, LOCAL_LOCATION, List.of()),
                null,
                true);
        return new QinIrClassDeclaration(
                null,
                LOCAL_LOCATION,
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(ofMethod));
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
