package com.qin.lang.backend.js;

import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves Java definite-assignment primitive locals do not become null-valued
 * TypeScript locals before the generated TS is compiled to JVM classes.
 */
public final class QinJsBackendJavaPrimitiveLocalDefaultSmokeTestMain {
    private QinJsBackendJavaPrimitiveLocalDefaultSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource("""
                class PrimitiveLocalDefaultProbe {
                    int pick(int node) {
                        int member;
                        boolean seen;
                        do {
                            member = node;
                            seen = true;
                        } while (member != node);
                        return seen ? member : -1;
                    }
                }
                """);

        String ts = new QinJsBackend(QinIrCodegenOptions.typeScript()).compileProgram(program);
        require(ts.contains("let member: number = 0.0;"), "uninitialized int local uses numeric default");
        require(ts.contains("let seen: boolean = false;"), "uninitialized boolean local uses boolean default");
        require(!ts.contains("let member: number = null;"), "int local must not use null");
        require(!ts.contains("let seen: boolean = null;"), "boolean local must not use null");

        System.out.println("QinJsBackendJavaPrimitiveLocalDefaultSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
