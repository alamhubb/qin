package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated TS __qin_java_functional locals keep static adapter calls.
 */
public final class QinJvmGeneratedTsJavaFunctionalApplyStaticSmokeTestMain {
    private QinJvmGeneratedTsJavaFunctionalApplyStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { __qin_java_functional } from "@qin/java-sdk-js";

                class GeneratedTsJavaFunctionalApplyProbe {
                  getOrCompute(key: any, computer: any): any {
                    const __qin_functional_computer_1 = __qin_java_functional(computer);
                    return __qin_functional_computer_1.apply(key);
                  }

                  getFromSupplier(sourceBody: any): any {
                    const __qin_functional_sourceBody_0 = __qin_java_functional(sourceBody);
                    return __qin_functional_sourceBody_0.get();
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            if (!compiled.containsKey("GeneratedTsJavaFunctionalApplyProbe")) {
                throw new IllegalStateException("Missing GeneratedTsJavaFunctionalApplyProbe class");
            }
            System.out.println("QinJvmGeneratedTsJavaFunctionalApplyStaticSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }
}
