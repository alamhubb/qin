package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinIrThisExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves the JVM backend can resolve an inherited local declaration method by
 * owner/count after typed argument resolution fails for an Object-typed local.
 */
public final class QinJvmInheritedCountFallbackInstanceCallSmokeTestMain {
    private QinJvmInheritedCountFallbackInstanceCallSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrClassDeclaration params = new QinIrClassDeclaration(
                    null,
                    "BackendInheritedParams",
                    QinIrTypeRef.classType("java.lang.Object"),
                    List.of(),
                    List.of(),
                    List.of(new QinIrMethodDeclaration(
                            "ok",
                            QinIrTypeRef.stringType(),
                            List.of(),
                            List.of(),
                            new QinIrStringLiteral("ok"),
                            null,
                            false)));
            QinIrClassDeclaration base = new QinIrClassDeclaration(
                    null,
                    "BackendInheritedBase",
                    QinIrTypeRef.classType("java.lang.Object"),
                    List.of(),
                    List.of(),
                    List.of(new QinIrMethodDeclaration(
                            "ClassExpression",
                            QinIrTypeRef.stringType(),
                            List.of(new QinIrParameter(
                                    "params",
                                    QinIrTypeRef.classType("BackendInheritedParams"),
                                    List.of())),
                            List.of(),
                            new QinIrInstanceMethodCallExpression(
                                    new QinIrIdentifierReference("params"),
                                    "ok",
                                    List.of()),
                            null,
                            false)));
            QinIrClassDeclaration middle = new QinIrClassDeclaration(
                    null,
                    "BackendInheritedMiddle",
                    QinIrTypeRef.classType("BackendInheritedBase"),
                    List.of(),
                    List.of(),
                    List.of());
            QinIrClassDeclaration parser = new QinIrClassDeclaration(
                    null,
                    "BackendInheritedParser",
                    QinIrTypeRef.classType("BackendInheritedMiddle"),
                    List.of(),
                    List.of(),
                    List.of(new QinIrMethodDeclaration(
                            "PrimaryExpression",
                            QinIrTypeRef.stringType(),
                            List.of(new QinIrParameter(
                                    "params",
                                    QinIrTypeRef.classType("java.lang.Object"),
                                    List.of())),
                            List.of(),
                            new QinIrInstanceMethodCallExpression(
                                    new QinIrThisExpression(),
                                    "ClassExpression",
                                    List.of(new QinIrIdentifierReference("params"))),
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
                    List.of(params, base, middle, parser));

            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            Loader loader = new Loader(compiled);
            Class<?> paramsClass = loader.loadClass("BackendInheritedParams");
            Object result = loader.loadClass("BackendInheritedParser")
                    .getDeclaredConstructor()
                    .newInstance()
                    .getClass()
                    .getDeclaredMethod("PrimaryExpression", Object.class)
                    .invoke(loader.loadClass("BackendInheritedParser").getDeclaredConstructor().newInstance(),
                            paramsClass.getDeclaredConstructor().newInstance());
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Expected inherited backend call result ok, got " + result);
            }
            System.out.println("QinJvmInheritedCountFallbackInstanceCallSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static final class Loader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private Loader(Map<String, byte[]> classes) {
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
