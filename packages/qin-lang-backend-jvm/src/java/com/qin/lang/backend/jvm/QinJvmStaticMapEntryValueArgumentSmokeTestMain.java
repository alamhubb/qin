package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrForEachStatement;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrTypeRef;

import java.util.List;
import java.util.Map;

/**
 * Proves a typed Map.Entry value keeps its generic List<V> type when selected
 * as an argument for a local static method.
 */
public final class QinJvmStaticMapEntryValueArgumentSmokeTestMain {
    private QinJvmStaticMapEntryValueArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrTypeRef tokenContributorType = QinIrTypeRef.classType("probe.TokenContributor");
        QinIrTypeRef listOfTokenContributor = QinIrTypeRef.classType(
                "java.util.List",
                List.of(tokenContributorType));
        QinIrTypeRef mapType = QinIrTypeRef.classType(
                "java.util.HashMap",
                List.of(QinIrTypeRef.classType("probe.TokenDomain"), listOfTokenContributor));
        QinIrTypeRef entryType = QinIrTypeRef.classType(
                "java.util.Map$Entry",
                List.of(QinIrTypeRef.classType("probe.TokenDomain"), listOfTokenContributor));
        QinIrClassDeclaration tokenDomain = new QinIrClassDeclaration(
                "probe",
                "TokenDomain",
                null,
                List.of(),
                List.of(),
                List.of());
        QinIrClassDeclaration tokenContributor = new QinIrClassDeclaration(
                "probe",
                "TokenContributor",
                null,
                List.of(),
                List.of(),
                List.of());
        QinIrClassDeclaration owner = new QinIrClassDeclaration(
                "probe",
                "Owner",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(
                        new QinIrMethodDeclaration(
                                "accept",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter("contributors", listOfTokenContributor, List.of())),
                                List.of(),
                                null,
                                List.of(),
                                List.of(),
                                null,
                                true),
                        new QinIrMethodDeclaration(
                                "run",
                                QinIrTypeRef.voidType(),
                                List.of(new QinIrParameter("byDomain", mapType, List.of())),
                                List.of(),
                                null,
                                List.of(new QinIrForEachStatement(
                                        "entry",
                                        new QinIrInstanceMethodCallExpression(
                                                new QinIrIdentifierReference("byDomain"),
                                                "entrySet",
                                                List.of()),
                                        entryType,
                                        List.of(new com.qin.lang.ir.QinIrStatementExpression(
                                                new QinIrStaticMethodCallExpression(
                                                        "Owner",
                                                        "probe.Owner",
                                                        "accept",
                                                        List.of(new QinIrInstanceMethodCallExpression(
                                                                new QinIrIdentifierReference("entry"),
                                                                "getValue",
                                                                List.of()))))))),
                                List.of(),
                                null,
                                false)),
                List.of(),
                false,
                false);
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
                List.of(tokenDomain, tokenContributor, owner));

        Map<String, byte[]> bytes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmStaticMapEntryValueArgumentSmokeTestMain.class.getClassLoader());
        Class<?> ownerClass = loader.define("probe.Owner", bytes.get("probe.Owner"));
        loader.define("probe.TokenDomain", bytes.get("probe.TokenDomain"));
        loader.define("probe.TokenContributor", bytes.get("probe.TokenContributor"));
        Object ownerInstance = ownerClass.getConstructor().newInstance();
        ownerClass.getMethod("run", java.util.HashMap.class).invoke(ownerInstance, new java.util.HashMap<>());

        System.out.println("QinJvmStaticMapEntryValueArgumentSmokeTestMain OK");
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
