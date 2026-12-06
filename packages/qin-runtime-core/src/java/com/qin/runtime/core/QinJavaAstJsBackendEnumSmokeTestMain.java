package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJavaAstJsBackendEnumSmokeTestMain {
    private QinJavaAstJsBackendEnumSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource("""
                package com.example;
                import java.lang.String;
                enum SourceType {
                    SCRIPT, MODULE
                }
                class ParserMode {
                    enum NestedMode { SCRIPT, MODULE }
                    private static final NestedMode DEFAULT = defaultMode();
                    private static NestedMode defaultMode() { return NestedMode.MODULE; }

                    boolean defaultIsModule() { return DEFAULT != null && DEFAULT == NestedMode.MODULE; }
                    boolean isModule(SourceType sourceType) {
                        return sourceType == SourceType.MODULE;
                    }
                    String snapshot() {
                        return isModule(SourceType.MODULE) + ":" + isModule(SourceType.SCRIPT) + ":"
                            + defaultIsModule() + ":" + SourceType.MODULE.name() + ":" + SourceType.MODULE.ordinal();
                    }
                }
                """);

        String generated = new QinJsBackend().compileProgram(program);
        Path root = Files.createTempDirectory("qin-java-ast-js-backend-enum-");
        Path module = root.resolve("enum.mjs");
        Files.writeString(module, generated + """
                const result = new ParserMode().snapshot();
                if (result !== "true:false:true:MODULE:1") throw new Error("Unexpected enum result " + result);
                """, StandardCharsets.UTF_8);
        Process node = new ProcessBuilder("node", module.toString()).redirectErrorStream(true).start();
        String output = new String(node.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (node.waitFor() != 0) {
            throw new IllegalStateException("Generated Java enum failed in Node:\n" + output);
        }
        System.out.println("QinJavaAstJsBackendEnumSmokeTestMain OK");
    }
}
