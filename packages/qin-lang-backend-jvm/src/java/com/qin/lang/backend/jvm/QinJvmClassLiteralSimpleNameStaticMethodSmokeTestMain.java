package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a generated class literal that carries a simple import name can still
 * call the real generated declaration static method. This is the shape of
 * RuntimeStore.getAllAtomNames(...) inside another generated module class.
 */
public final class QinJvmClassLiteralSimpleNameStaticMethodSmokeTestMain {
    private QinJvmClassLiteralSimpleNameStaticMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration runtimeStore = new QinIrClassDeclaration(
                "demo",
                "RuntimeStore",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(runtimeStoreMethod()));
        QinIrClassDeclaration csstsInit = new QinIrClassDeclaration(
                "demo",
                "CsstsInit",
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(csstsInitMethod()));
        QinIrProgram runtimeStoreProgram = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(runtimeStore));
        QinIrProgram csstsInitProgram = new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(csstsInit));

        Map<String, QinIrClassDeclaration> externalDeclarations = Map.of(
                runtimeStore.binaryName(), runtimeStore,
                runtimeStore.simpleName(), runtimeStore);
        QinJvmDeclarationClassEmitter emitter = new QinJvmDeclarationClassEmitter();
        Map<String, byte[]> compiled = new java.util.LinkedHashMap<>();
        compiled.putAll(emitter.compileAllClasses(runtimeStoreProgram));
        compiled.putAll(emitter.compileAllClasses(csstsInitProgram, externalDeclarations));
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        for (Map.Entry<String, byte[]> entry : compiled.entrySet()) {
            loader.define(entry.getKey(), entry.getValue());
        }
        Object instance = loader.loadClass(csstsInit.binaryName()).getDeclaredConstructor().newInstance();
        Object result = instance.getClass().getDeclaredMethod("call", Object.class).invoke(instance, "atom");
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Unexpected simple-name static call result: " + result);
        }
        System.out.println("QinJvmClassLiteralSimpleNameStaticMethodSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration runtimeStoreMethod() {
        return new QinIrMethodDeclaration(
                "getAllAtomNames",
                QinIrTypeRef.booleanType(),
                List.of(new QinIrParameter(
                        "filterGroup",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of())),
                List.of(),
                null,
                List.of(new QinIrReturnStatement(new QinIrBooleanLiteral(true))),
                List.of(),
                null,
                true);
    }

    private static QinIrMethodDeclaration csstsInitMethod() {
        List<QinIrStatement> body = List.of(new QinIrReturnStatement(new QinIrInstanceMethodCallExpression(
                new QinIrJavaClassLiteralExpression("RuntimeStore", "RuntimeStore"),
                "getAllAtomNames",
                List.of(new QinIrIdentifierReference("filterGroup")))));
        return new QinIrMethodDeclaration(
                "call",
                QinIrTypeRef.booleanType(),
                List.of(new QinIrParameter(
                        "filterGroup",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of())),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
