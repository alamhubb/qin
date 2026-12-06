package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrExpressionStatement;
import com.qin.lang.ir.QinIrJavaImport;
import com.qin.lang.ir.QinIrJavaInstanceMethodCall;
import com.qin.lang.ir.QinIrJavaMethodReferenceExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinJsBackendJavaTreeSetSmokeTestMain {
    private QinJsBackendJavaTreeSetSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinIrProgram(
                List.of(
                        new QinIrConstDeclaration(
                                "treeSupplier",
                                new QinIrJavaMethodReferenceExpression(
                                        "TreeSet",
                                        "java.util.TreeSet",
                                        "new")),
                        new QinIrConstDeclaration(
                                "set",
                                new QinIrJavaNewExpression(
                                        "TreeSet",
                                        "java.util.TreeSet",
                                        List.of()))),
                List.<QinIrExpressionStatement>of(),
                List.of(),
                List.of(),
                List.of(
                        new QinIrJavaImport(
                                "java:java.util",
                                "TreeSet",
                                "TreeSet",
                                "java.util.TreeSet"),
                        new QinIrJavaImport(
                                "java:java.util.stream",
                                "Collectors",
                                "Collectors",
                                "java.util.stream.Collectors")),
                List.of(),
                List.of(),
                List.of(
                        new QinIrJavaInstanceMethodCall(
                                "set",
                                "java.util.TreeSet",
                                "add",
                                List.of(new QinIrStringLiteral("b"))),
                        new QinIrJavaInstanceMethodCall(
                                "set",
                                "java.util.TreeSet",
                                "add",
                                List.of(new QinIrStringLiteral("a"))),
                        new QinIrJavaInstanceMethodCall(
                                "set",
                                "java.util.TreeSet",
                                "add",
                                List.of(new QinIrStringLiteral("b")))),
                List.of(),
                List.of());

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("class __QinJavaUtilTreeSet"), "TreeSet runtime shim");
        require(generated.contains("const TreeSet = __QinJavaUtilTreeSet;"), "TreeSet import alias");
        require(generated.contains("const Collectors = __QinJavaUtilStreamCollectors;"), "Collectors import alias");
        require(generated.contains("toCollection(supplier)"), "Collectors.toCollection runtime");
        require(generated.contains("const treeSupplier = (() => new __QinJavaUtilTreeSet());"),
                "TreeSet constructor method reference lowering");
        require(!generated.contains("TreeSet.new.bind(TreeSet)"), "no constructor reference property fallback");
        require(generated.contains("set.add(\"b\");"), "TreeSet instance add call");

        Method overloadClassTypeGuard = QinJsBackend.class.getDeclaredMethod(
                "overloadClassTypeGuard",
                String.class,
                String.class);
        overloadClassTypeGuard.setAccessible(true);
        String setGuard = (String) overloadClassTypeGuard.invoke(new QinJsBackend(), "candidate", "java.util.Set");
        String collectionGuard = (String) overloadClassTypeGuard.invoke(
                new QinJsBackend(),
                "candidate",
                "java.util.Collection");
        require(setGuard.contains("__qin_instanceof__(candidate, __QinJavaUtilTreeSet)"),
                "TreeSet Set assignability");
        require(collectionGuard.contains("__qin_instanceof__(candidate, __QinJavaUtilTreeSet)"),
                "TreeSet Collection assignability");

        Path root = Files.createTempDirectory("qin-js-backend-tree-set-");
        Files.writeString(root.resolve("qin.config.js"), "export default { name: \"qin-js-backend-tree-set\" };\n",
                StandardCharsets.UTF_8);
        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                generated
                        + "\nconst natural = set.toArray().join(\",\") + \":\" + set.size();\n"
                        + "natural + \"|\" + (typeof treeSupplier);\n",
                "js_backend_tree_set");
        if (!"a,b:2|function".equals(result)) {
            throw new IllegalStateException("Expected generated TreeSet sort/dedup result, got: " + result);
        }
        System.out.println("QinJsBackendJavaTreeSetSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
