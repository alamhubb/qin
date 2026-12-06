package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrElementAccessExpression;
import com.qin.lang.ir.QinIrForEachStatement;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves generated SubhutiCst aliases keep one JVM owner inside nested builders.
 */
public final class QinJvmGeneratedSubhutiCstBuilderAliasSmokeTestMain {
    private static final String GENERATED_CST = "com_subhuti_struct_SubhutiCst";
    private static final String GENERATED_BUILDER = "com_subhuti_struct_SubhutiCst$Builder";
    private static final String GENERATED_TOKEN = "com_subhuti_struct_SubhutiCreateToken";
    private static final String GENERATED_ARRAY_CONSUMER = "com_subhuti_lexer_SubhutiLexerVocabulary";

    private QinJvmGeneratedSubhutiCstBuilderAliasSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrClassDeclaration cst = new QinIrClassDeclaration(
                null,
                GENERATED_CST,
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "getChildren",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(),
                        List.of(),
                        new QinIrStaticMethodCallExpression(
                                "List",
                                "java.util.List",
                                "of",
                                List.of()))));
        QinIrClassDeclaration builder = new QinIrClassDeclaration(
                null,
                GENERATED_BUILDER,
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "from",
                        QinIrTypeRef.classType("java.lang.Object"),
                        List.of(new QinIrParameter(
                                "cst",
                                QinIrTypeRef.classType(GENERATED_CST),
                                List.of())),
                        List.of(),
                        new QinIrElementAccessExpression(
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("cst"),
                                        "getChildren",
                                        List.of()),
                                new QinIrNumberLiteral(0.0)))));
        QinIrClassDeclaration token = new QinIrClassDeclaration(
                null,
                GENERATED_TOKEN,
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "hasExactFixedValue",
                        QinIrTypeRef.booleanType(),
                        List.of(),
                        List.of(),
                        new QinIrBooleanLiteral(false))));
        QinIrTypeRef tokenArrayType = QinIrTypeRef.classType(
                "java.lang.Object[]",
                List.of(QinIrTypeRef.classType(GENERATED_TOKEN)));
        QinIrClassDeclaration arrayConsumer = new QinIrClassDeclaration(
                null,
                GENERATED_ARRAY_CONSUMER,
                QinIrTypeRef.classType("java.lang.Object"),
                List.of(),
                List.of(),
                List.of(new QinIrMethodDeclaration(
                        "scan",
                        QinIrTypeRef.booleanType(),
                        List.of(new QinIrParameter("tokens", tokenArrayType, List.of())),
                        List.of(),
                        null,
                        List.of(
                                new QinIrForEachStatement(
                                        "token",
                                        new QinIrIdentifierReference("tokens"),
                                        QinIrTypeRef.classType(GENERATED_TOKEN),
                                        List.of(new QinIrStatementExpression(
                                                new QinIrInstanceMethodCallExpression(
                                                        new QinIrIdentifierReference("token"),
                                                        "hasExactFixedValue",
                                                        List.of())))),
                                new QinIrReturnStatement(new QinIrBooleanLiteral(false))),
                        List.of(),
                        null,
                        false)));

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(new QinIrProgram(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(cst, builder, token, arrayConsumer)));
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> cstClass = loader.loadClass(GENERATED_CST);
        Class<?> builderClass = loader.loadClass(GENERATED_BUILDER);
        Class<?> tokenClass = loader.loadClass(GENERATED_TOKEN);
        Class<?> arrayConsumerClass = loader.loadClass(GENERATED_ARRAY_CONSUMER);
        Object cstInstance = cstClass.getDeclaredConstructor().newInstance();
        Object builderInstance = builderClass.getDeclaredConstructor().newInstance();
        Object result = builderClass.getDeclaredMethod("from", cstClass).invoke(builderInstance, cstInstance);
        if (result != null) {
            throw new IllegalStateException("Expected null children result, got " + result);
        }
        Object tokenInstance = tokenClass.getDeclaredConstructor().newInstance();
        Object tokens = java.lang.reflect.Array.newInstance(tokenClass, 1);
        java.lang.reflect.Array.set(tokens, 0, tokenInstance);
        Object arrayConsumerInstance = arrayConsumerClass.getDeclaredConstructor().newInstance();
        Object scanResult = arrayConsumerClass.getDeclaredMethod("scan", Object[].class)
                .invoke(arrayConsumerInstance, tokens);
        if (!Boolean.FALSE.equals(scanResult)) {
            throw new IllegalStateException("Expected false scan result, got " + scanResult);
        }
        System.out.println("QinJvmGeneratedSubhutiCstBuilderAliasSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            super(QinJvmGeneratedSubhutiCstBuilderAliasSmokeTestMain.class.getClassLoader());
            this.classes = Map.copyOf(classes);
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                throw new ClassNotFoundException(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
