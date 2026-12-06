package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated switch-pattern lowering keeps the assigned pattern alias
 * statically typed inside the instanceof branch.
 */
public final class QinJvmGeneratedInstanceofAssignmentNarrowingSmokeTestMain {
    private QinJvmGeneratedInstanceofAssignmentNarrowingSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import {
                  __QinJavaUtilList,
                  __qin_collection_size__,
                  __qin_instanceof__,
                  __qin_java_functional
                } from "@qin/java-sdk-js";

                class Definition {
                }

                class Ll1Definition extends Definition {
                  candidates(): __QinJavaUtilList<__QinJavaUtilList<number | null>> {
                    return __QinJavaUtilList.of(__QinJavaUtilList.of(1));
                  }
                }

                class InstanceofAssignmentNarrowingProbe {
                  accept(candidates: __QinJavaUtilList<number | null>): boolean {
                    return __qin_collection_size__(candidates) >= 0;
                  }

                  run(): boolean {
                    let ll1: any = null;
                    let definition: Definition = new Ll1Definition();
                    return (() => {
                      const __switch_discriminant = definition;
                      if ((__qin_instanceof__(__switch_discriminant, Ll1Definition)
                          && (ll1 = __switch_discriminant, true))) {
                        return ll1.candidates().stream().allMatch(__qin_java_functional((candidates) => {
                          return this.accept(candidates);
                        }));
                      }
                      return false;
                    })();
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            if (!compiled.containsKey("InstanceofAssignmentNarrowingProbe")) {
                throw new IllegalStateException("Missing compiled probe class: " + compiled.keySet());
            }
            System.out.println("QinJvmGeneratedInstanceofAssignmentNarrowingSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
            System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }
}
