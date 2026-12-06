package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves cross-module generated TS constructors keep their flattened class
 * owner instead of being remapped to a same-named Java reflection class.
 */
public final class QinJvmGeneratedSourceConstructorNoReflectionSmokeTestMain {
    private QinJvmGeneratedSourceConstructorNoReflectionSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class GeneratedConstructorReferenceProbe {
                  make(flag: boolean): any {
                    return new com_example_Target("x", flag)
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            System.out.println("QinJvmGeneratedSourceConstructorNoReflectionSmokeTestMain passed.");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }
}
