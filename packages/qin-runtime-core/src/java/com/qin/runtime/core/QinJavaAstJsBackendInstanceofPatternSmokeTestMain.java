package com.qin.runtime.core;

import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParserFacade;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJavaAstJsBackendInstanceofPatternSmokeTestMain {
    private QinJavaAstJsBackendInstanceofPatternSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource("""
                class MethodKey {
                    boolean same(Object obj) {
                        if (!(obj instanceof MethodKey other)) {
                            return false;
                        }
                        return true;
                    }

                    int value() {
                        return 5;
                    }

                    int guardedValue(Object obj) {
                        if (!(obj instanceof MethodKey key)) {
                            throw new IllegalArgumentException("Expected key");
                        }
                        return key.value();
                    }

                    int loopValue(Object obj) {
                        int result = 0;
                        while (obj instanceof MethodKey key) {
                            result += key.value();
                            obj = null;
                        }
                        return result;
                    }
                }

                class Grammar {
                    private static final int OFFSET = 7;
                    private static int normalize(int value) { return value + OFFSET; }

                    static class Key {
                        private final int normalized;
                        Key(int value) { normalized = normalize(value); }
                        int value() { return normalized; }
                        int offset() { return OFFSET; }
                    }
                }
                """);

        String generated = new QinJsBackend().compileProgram(program);
        new QinParserFacade().parseSource(generated);

        Path root = Files.createTempDirectory("qin-java-ast-js-backend-instanceof-pattern-");
        Path module = root.resolve("instanceof-pattern.mjs");
        Files.writeString(module,
                generated + """
                        const key = new MethodKey();
                        let rejection = false;
                        try { key.guardedValue(null); } catch (error) { rejection = error.message === "Expected key"; }
                        const result = [key.same(key), key.same(null), key.guardedValue(key), rejection,
                            key.loopValue(key), key.loopValue(null)].join(":");
                        if (result !== "true:false:5:true:5:0") throw new Error("Unexpected result " + result);
                        const variant = new Grammar$Key(3);
                        if (variant.value() !== 10 || variant.offset() !== 7) {
                            throw new Error("Wrong enclosing static member in nested class");
                        }
                        """,
                StandardCharsets.UTF_8);
        Process process = new ProcessBuilder("node", module.toString()).redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (process.waitFor() != 0) {
            throw new IllegalStateException("Generated pattern JavaScript failed:\n" + output);
        }

        System.out.println("QinJavaAstJsBackendInstanceofPatternSmokeTestMain OK");
    }
}
