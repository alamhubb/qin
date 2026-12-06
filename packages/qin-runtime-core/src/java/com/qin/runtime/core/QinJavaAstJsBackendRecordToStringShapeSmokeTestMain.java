package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJavaAstJsBackendRecordToStringShapeSmokeTestMain {
    private QinJavaAstJsBackendRecordToStringShapeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource("""
                record Product(
                    int a0, int a1, int a2, int a3,
                    int a4, int a5, int a6, int a7,
                    int a8, int a9, int a10, int a11
                ) {}
                """);
        String generated = new QinJsBackend().compileProgram(program);
        require(generated.contains("].join(\"\")"),
                "record toString is emitted as shallow array join");
        require(!generated.contains("return \"Product[\" + \"a0=\""),
                "record toString must not emit a long binary + chain");

        Path root = Files.createTempDirectory("qin-java-record-to-string-shape-");
        Files.writeString(
                root.resolve("qin.config.js"),
                "export default { name: \"qin-java-record-to-string-shape\" };\n",
                StandardCharsets.UTF_8);
        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                generated + "\n({ ok: new Product(0,1,2,3,4,5,6,7,8,9,10,11) != null });\n",
                "java_record_to_string_shape");
        if (!(result instanceof java.util.Map<?, ?> map)) {
            throw new IllegalStateException("Expected map result, got: " + result);
        }
        require(Boolean.TRUE.equals(map.get("ok")), "record runtime loads after shallow toString rewrite");
        System.out.println("QinJavaAstJsBackendRecordToStringShapeSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
