package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves Collections.nCopies(count, value) lowers to the fixed JDK static
 * method instead of reflection or dynamic JavaScript invocation.
 */
public final class QinJvmCollectionsNCopiesStaticFacadeSmokeTestMain {
    private QinJvmCollectionsNCopiesStaticFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrClassDeclaration declaration = new QinIrClassDeclaration(
                    null,
                    "CollectionsNCopiesStaticFacadeProbe",
                    QinIrTypeRef.classType("java.lang.Object"),
                    List.of(),
                    List.of(),
                    List.of(method()));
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
                    List.of(declaration));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("count").invoke(instance);
            if (!(result instanceof Number number) || number.intValue() != 3) {
                throw new IllegalStateException("Unexpected Collections.nCopies static facade result: " + result);
            }
            System.out.println("QinJvmCollectionsNCopiesStaticFacadeSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

    private static QinIrMethodDeclaration method() {
        QinIrStaticMethodCallExpression nCopies = new QinIrStaticMethodCallExpression(
                "__QinJavaUtilCollections",
                "java.util.Collections",
                "nCopies",
                List.of(new QinIrNumberLiteral(3.0d), new QinIrNumberLiteral(7.0d)));
        QinIrInstanceMethodCallExpression size = new QinIrInstanceMethodCallExpression(
                new QinIrIdentifierReference("values"),
                "java.util.List",
                "size",
                List.of());
        List<QinIrStatement> body = List.of(
                new QinIrLocalDeclarationStatement(
                        "values",
                        nCopies,
                        QinIrTypeRef.classType("java.util.List", List.of(QinIrTypeRef.intType()))),
                new QinIrReturnStatement(size));
        return new QinIrMethodDeclaration(
                "count",
                QinIrTypeRef.intType(),
                List.of(),
                List.of(),
                null,
                body,
                List.of(),
                null,
                false);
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
