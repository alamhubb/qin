package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves simple-name/generated Java owners still resolve static call
 * descriptors to the generated local class before reflected Java owners.
 */
public final class QinJvmGeneratedLocalStaticMethodDescriptorOwnerSmokeTestMain {
    private static final String LOCAL_POSITION = "com_subhuti_struct_SubhutiPosition";
    private static final String LOCAL_LOCATION = "com_subhuti_struct_SubhutiSourceLocation";
    private static final String NATIVE_POSITION = "com.subhuti.struct.SubhutiPosition";
    private static final String NATIVE_LOCATION = "com.subhuti.struct.SubhutiSourceLocation";

    private QinJvmGeneratedLocalStaticMethodDescriptorOwnerSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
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
                List.of(localPosition(), localLocation(), probe()));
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

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(
                program,
                Map.of(
                        NATIVE_LOCATION, externalLocation,
                        "SubhutiSourceLocation", simpleExternalLocation));
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> positionClass = loader.loadClass(LOCAL_POSITION);
        Class<?> locationClass = loader.loadClass(LOCAL_LOCATION);
        Class<?> probeClass = loader.loadClass("GeneratedLocalStaticDescriptorProbe");
        Object start = positionClass.getDeclaredConstructor().newInstance();
        Object end = positionClass.getDeclaredConstructor().newInstance();
        Object result = probeClass
                .getDeclaredMethod("copy", positionClass, positionClass)
                .invoke(probeClass.getDeclaredConstructor().newInstance(), start, end);
        if (!locationClass.isInstance(result)) {
            throw new IllegalStateException("Expected generated local source location, got " + result);
        }
        System.out.println("QinJvmGeneratedLocalStaticMethodDescriptorOwnerSmokeTestMain OK");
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

    private static QinIrClassDeclaration probe() {
        QinIrMethodDeclaration copyMethod = new QinIrMethodDeclaration(
                "copy",
                QinIrTypeRef.classType(LOCAL_LOCATION),
                List.of(
                        new QinIrParameter("start", QinIrTypeRef.classType(LOCAL_POSITION), List.of()),
                        new QinIrParameter("end", QinIrTypeRef.classType(LOCAL_POSITION), List.of())),
                List.of(),
                new QinIrStaticMethodCallExpression(
                        "SubhutiSourceLocation",
                        "SubhutiSourceLocation",
                        "of",
                        List.of(new QinIrIdentifierReference("start"), new QinIrIdentifierReference("end"))),
                null);
        return new QinIrClassDeclaration(
                null,
                "GeneratedLocalStaticDescriptorProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(copyMethod));
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
