package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrExpressionStatement;
import com.qin.lang.ir.QinIrJavaImport;
import com.qin.lang.ir.QinIrJavaInstanceMethodCall;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStringLiteral;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinJsBackendJavaArrayDequeSmokeTestMain {
    private QinJsBackendJavaArrayDequeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinIrProgram(
                List.of(new QinIrConstDeclaration(
                        "deque",
                        new QinIrJavaNewExpression(
                                "ArrayDeque",
                                "java.util.ArrayDeque",
                                List.of()))),
                List.<QinIrExpressionStatement>of(),
                List.of(),
                List.of(),
                List.of(new QinIrJavaImport(
                        "java:java.util",
                        "ArrayDeque",
                        "ArrayDeque",
                        "java.util.ArrayDeque")),
                List.of(),
                List.of(),
                List.of(
                        new QinIrJavaInstanceMethodCall(
                                "deque",
                                "java.util.ArrayDeque",
                                "addLast",
                                List.of(new QinIrStringLiteral("tail"))),
                        new QinIrJavaInstanceMethodCall(
                                "deque",
                                "java.util.ArrayDeque",
                                "push",
                                List.of(new QinIrStringLiteral("head")))),
                List.of(),
                List.of());

        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("class __QinJavaUtilArrayDeque"), "ArrayDeque runtime shim");
        require(generated.contains("const ArrayDeque = __QinJavaUtilArrayDeque;"), "ArrayDeque import alias");
        require(generated.contains("deque.addLast(\"tail\");"), "instance addLast call");
        require(generated.contains("deque.push(\"head\");"), "instance push call");

        Path root = Files.createTempDirectory("qin-js-backend-array-deque-");
        Files.writeString(root.resolve("qin.config.js"), "export default { name: \"qin-js-backend-array-deque\" };\n",
                StandardCharsets.UTF_8);
        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                generated
                        + "\ndeque.addLast(\"last\");\n"
                        + "const first = deque.removeFirst();\n"
                        + "const second = deque.removeFirst();\n"
                        + "first + \":\" + second + \":\" + deque.size();\n",
                "js_backend_array_deque");
        if (!"head:tail:1".equals(result)) {
            throw new IllegalStateException("Expected generated ArrayDeque FIFO/stack result, got: " + result);
        }
        System.out.println("QinJsBackendJavaArrayDequeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
