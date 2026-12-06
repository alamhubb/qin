package com.qin.lang.backend.js;

import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrSwitchCase;
import com.qin.lang.ir.QinIrSwitchStatement;

public final class QinJsBackendJavaArrowSwitchNoFallthroughSmokeTestMain {
    private QinJsBackendJavaArrowSwitchNoFallthroughSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                package com.example;

                class ArrowSwitchProbe {
                    String classify(String kind) {
                        String result = "other";
                        switch (kind) {
                            case "a" -> {
                                result = "a";
                            }
                            case "b" -> {
                                result = "b";
                            }
                            default -> {
                                result = "other";
                            }
                        }
                        return result;
                    }
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration probe = program.classDeclarations().get(0);
        QinIrMethodDeclaration classify = probe.methods().get(0);
        QinIrSwitchStatement switchStatement = classify.bodyStatements().stream()
                .filter(QinIrSwitchStatement.class::isInstance)
                .map(QinIrSwitchStatement.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Expected Java switch rule to lower to switch IR"));
        for (QinIrSwitchCase switchCase : switchStatement.cases()) {
            if (switchCase.fallthroughAllowed()) {
                throw new IllegalStateException("Java switch rule case must not allow fallthrough: " + switchCase);
            }
        }

        String generated = new QinJsBackend().compileProgram(program);
        int firstCase = generated.indexOf("case \"a\": {");
        int secondCase = generated.indexOf("case \"b\": {");
        int defaultCase = generated.indexOf("default: {");
        if (firstCase < 0 || secondCase < 0 || defaultCase < 0) {
            throw new IllegalStateException("Generated JavaScript did not contain expected switch cases:\n" + generated);
        }
        requireBreakBefore(generated, firstCase, secondCase, "case \"a\"");
        requireBreakBefore(generated, secondCase, defaultCase, "case \"b\"");
        requireBreakBefore(generated, defaultCase, generated.indexOf("return result;"), "default");
        System.out.println("QinJsBackendJavaArrowSwitchNoFallthroughSmokeTestMain OK");
    }

    private static void requireBreakBefore(String generated, int start, int end, String label) {
        if (end < 0 || !generated.substring(start, end).contains("break;")) {
            throw new IllegalStateException("Missing non-fallthrough break for " + label + ":\n" + generated);
        }
    }
}
