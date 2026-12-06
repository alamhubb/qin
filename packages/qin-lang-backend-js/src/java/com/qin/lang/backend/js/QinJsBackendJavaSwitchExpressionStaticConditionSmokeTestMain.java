package com.qin.lang.backend.js;

import com.qin.lang.frontend.adapter.QinJavaAstIrLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves Java switch expressions lower to explicit static condition chains
 * instead of TS switch statements that can fall through to nullable primitive
 * results after module-class compilation.
 */
public final class QinJsBackendJavaSwitchExpressionStaticConditionSmokeTestMain {
    private QinJsBackendJavaSwitchExpressionStaticConditionSmokeTestMain() {
    }

    public static void main(String[] args) {
        String javaSource = """
                package probe;

                import com.subhuti.parser.SubhutiStaticGrammar.NodeKind;

                class JavaSwitchExpressionStaticConditionProbe {
                    static boolean mustConsume(NodeKind kind) {
                        return switch (kind) {
                            case CONSUME -> true;
                            case CALL, GATE -> false;
                        };
                    }
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(javaSource);
        String generated = new QinJsBackend().compileProgram(program);
        if (generated.contains("switch (")) {
            throw new IllegalStateException("Switch expression must not emit a TS switch statement:\n" + generated);
        }
        if (!generated.contains("const __switch_discriminant = kind;")) {
            throw new IllegalStateException("Missing static switch discriminant binding:\n" + generated);
        }
        if (!generated.contains("__switch_discriminant === SubhutiStaticGrammar$NodeKind.__qin_field_CONSUME")) {
            throw new IllegalStateException("Missing first static switch condition:\n" + generated);
        }
        if (!generated.contains("__switch_discriminant === SubhutiStaticGrammar$NodeKind.__qin_field_CALL")
                || !generated.contains("__switch_discriminant === SubhutiStaticGrammar$NodeKind.__qin_field_GATE")) {
            throw new IllegalStateException("Missing grouped static switch condition:\n" + generated);
        }
        System.out.println("QinJsBackendJavaSwitchExpressionStaticConditionSmokeTestMain OK");
    }
}
