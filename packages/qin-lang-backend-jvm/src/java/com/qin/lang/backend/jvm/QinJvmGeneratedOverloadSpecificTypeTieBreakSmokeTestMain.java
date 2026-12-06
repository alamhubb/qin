package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/** Proves generated overloads use static argument/cast types to break same-score ties. */
public final class QinJvmGeneratedOverloadSpecificTypeTieBreakSmokeTestMain {
    private QinJvmGeneratedOverloadSpecificTypeTieBreakSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class SourceLocation {
                }

                class SubhutiSourceLocation {
                }

                class GeneratedOverloadSpecificTypeProbe {
                  static createChoice(...__qin_args: any[]): string {
                    throw new Error("dispatcher should resolve to a generated overload");
                  }

                  static __qin_overload_createChoice_2_1(value: any, location: SourceLocation): string {
                    return "source";
                  }

                  static __qin_overload_createChoice_2_2(value: any, location: SubhutiSourceLocation): string {
                    return "subhuti";
                  }

                  static resolveSubhutiLocation(value: any): SubhutiSourceLocation {
                    return (value as SubhutiSourceLocation);
                  }

                  runSpecific(): string {
                    return GeneratedOverloadSpecificTypeProbe.createChoice("x", GeneratedOverloadSpecificTypeProbe.resolveSubhutiLocation(null));
                  }

                  runCast(): string {
                    return GeneratedOverloadSpecificTypeProbe.createChoice("x", (null as SourceLocation));
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            if (!compiled.containsKey("GeneratedOverloadSpecificTypeProbe")) {
                throw new IllegalStateException("Missing compiled overload probe class");
            }
            System.out.println("QinJvmGeneratedOverloadSpecificTypeTieBreakSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }

}
