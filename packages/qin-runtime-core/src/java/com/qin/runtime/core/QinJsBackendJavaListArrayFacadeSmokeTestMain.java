package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinJsBackendJavaListArrayFacadeSmokeTestMain {
    private QinJsBackendJavaListArrayFacadeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinIrProgram(
                List.of(
                        new QinIrConstDeclaration(
                                "tokens",
                                new QinIrArrayLiteral(List.of(
                                        new QinIrStringLiteral("a"),
                                        new QinIrStringLiteral("b")))),
                        new QinIrConstDeclaration(
                                "empty",
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("tokens"),
                                        "java.util.List",
                                        "isEmpty",
                                        List.of())),
                        new QinIrConstDeclaration(
                                "size",
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("tokens"),
                                        "java.util.List",
                                        "size",
                                        List.of())),
                        new QinIrConstDeclaration(
                                "second",
                                new QinIrInstanceMethodCallExpression(
                                        new QinIrIdentifierReference("tokens"),
                                        "java.util.List",
                                        "get",
                                        List.of(new QinIrNumberLiteral(1))))),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("Array.isArray(__qin_collection) ? __qin_collection.length === 0"),
                "array-backed List.isEmpty lowering");
        require(generated.contains("Array.isArray(__qin_collection) ? __qin_collection.length"),
                "array-backed List.size lowering");
        require(generated.contains("Array.isArray(__qin_collection) ? __qin_collection[Number(__qin_index)]"),
                "array-backed List.get lowering");

        Path root = Files.createTempDirectory("qin-js-backend-list-array-facade-");
        Files.writeString(root.resolve("qin.config.js"), "export default { name: \"qin-js-backend-list-array-facade\" };\n",
                StandardCharsets.UTF_8);
        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                generated + "\n[empty, size, second].join(\":\");\n",
                "js_backend_list_array_facade");
        if (!"false:2:b".equals(result)) {
            throw new IllegalStateException("Expected generated List/array facade result, got: " + result);
        }
        System.out.println("QinJsBackendJavaListArrayFacadeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
