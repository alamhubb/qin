package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java SDK boolean lowering uses an explicit static boolean comparison
 * instead of JavaScript truthy semantics for untyped generated JS parameters.
 */
public final class QinJvmJavaSdkBooleanConditionalStaticSmokeTestMain {
    private QinJvmJavaSdkBooleanConditionalStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class __QinJavaIoDataOutputStream {
                  writeByte(value) {}

                  writeBoolean(value) {
                    this.writeByte(value === true ? 1 : 0)
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            System.out.println("QinJvmJavaSdkBooleanConditionalStaticSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

}
