package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves that super() targeting a local varargs superclass constructor emits
 * an empty varargs array and invokes the real ([Ljava/lang/Object;)V descriptor.
 */
public final class QinJvmSuperVarargsConstructorSmokeTestMain {
    private QinJvmSuperVarargsConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        proveDirectVarargsSuperConstructor();
        proveExternalFullDeclarationBeatsLocalShell();
        proveSynthesizedLocalPassThroughConstructorIsResolvable();
        System.out.println("QinJvmSuperVarargsConstructorSmokeTestMain OK");
    }

    private static void proveDirectVarargsSuperConstructor() throws Exception {
        QinIrClassDeclaration superDeclaration = varargsSuperDeclaration();
        QinIrClassDeclaration subDeclaration = subDeclaration("SubVarargsConstructorProbe");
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
                List.of(superDeclaration, subDeclaration));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("SuperVarargsConstructorProbe", compiled.get("SuperVarargsConstructorProbe"));
        Class<?> subClass = loader.define("SubVarargsConstructorProbe", compiled.get("SubVarargsConstructorProbe"));
        subClass.getDeclaredConstructor().newInstance();
    }

    private static void proveSynthesizedLocalPassThroughConstructorIsResolvable() throws Exception {
        QinIrClassDeclaration rootDeclaration = new QinIrClassDeclaration(
                null,
                "RootVarargsConstructorProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "__qin_args",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                true)),
                        List.of(),
                        null)));
        QinIrClassDeclaration middleDeclaration = new QinIrClassDeclaration(
                null,
                "MiddleVarargsConstructorProbe",
                QinIrTypeRef.classType("RootVarargsConstructorProbe"),
                List.of(),
                List.of(),
                List.of());
        QinIrClassDeclaration leafDeclaration = new QinIrClassDeclaration(
                null,
                "LeafVarargsConstructorProbe",
                QinIrTypeRef.classType("MiddleVarargsConstructorProbe"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        true,
                        null,
                        false)));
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
                List.of(rootDeclaration, middleDeclaration, leafDeclaration));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("RootVarargsConstructorProbe", compiled.get("RootVarargsConstructorProbe"));
        loader.define("MiddleVarargsConstructorProbe", compiled.get("MiddleVarargsConstructorProbe"));
        Class<?> leafClass = loader.define("LeafVarargsConstructorProbe", compiled.get("LeafVarargsConstructorProbe"));
        leafClass.getDeclaredConstructor().newInstance();
    }

    private static void proveExternalFullDeclarationBeatsLocalShell() throws Exception {
        QinIrClassDeclaration fullSuperDeclaration = varargsSuperDeclaration();
        QinIrClassDeclaration shellSuperDeclaration = new QinIrClassDeclaration(
                null,
                "SuperVarargsConstructorProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "helper",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        null)));
        QinIrClassDeclaration subDeclaration = subDeclaration("SubVarargsConstructorShellProbe");

        QinJvmDeclarationClassEmitter emitter = new QinJvmDeclarationClassEmitter();
        Map<String, byte[]> fullSuperCompiled = emitter.compileAllClasses(new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(fullSuperDeclaration)));
        Map<String, byte[]> subCompiled = emitter.compileAllClasses(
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
                        List.of(shellSuperDeclaration, subDeclaration)),
                Map.of(fullSuperDeclaration.binaryName(), fullSuperDeclaration));

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        loader.define("SuperVarargsConstructorProbe", fullSuperCompiled.get("SuperVarargsConstructorProbe"));
        Class<?> subClass = loader.define(
                "SubVarargsConstructorShellProbe",
                subCompiled.get("SubVarargsConstructorShellProbe"));
        subClass.getDeclaredConstructor().newInstance();
    }

    private static QinIrClassDeclaration varargsSuperDeclaration() {
        return new QinIrClassDeclaration(
                null,
                "SuperVarargsConstructorProbe",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(new QinIrParameter(
                                "__qin_args",
                                QinIrTypeRef.classType("java.lang.Object[]"),
                                List.of(),
                                true)),
                        List.of(),
                        null)));
    }

    private static QinIrClassDeclaration subDeclaration(String name) {
        return new QinIrClassDeclaration(
                null,
                name,
                QinIrTypeRef.classType("SuperVarargsConstructorProbe"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "constructor",
                        QinIrTypeRef.voidType(),
                        List.of(),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        true,
                        null,
                        false)));
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
