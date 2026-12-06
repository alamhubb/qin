package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/** Proves static call matching uses cast and generated instance-return type evidence. */
public final class QinJvmStaticCallEffectiveArgumentTypeSmokeTestMain {
    private QinJvmStaticCallEffectiveArgumentTypeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class Expression {
                }

                class Pattern {
                }

                class SubhutiSourceLocation {
                }

                class SubhutiCst {
                  getLocation(): SubhutiSourceLocation {
                    return null as SubhutiSourceLocation;
                  }
                }

                class SpreadElement {
                  argument(): Expression {
                    return null as any;
                  }
                }

                class AstCreateUtils {
                  static createRestElement(argument: Pattern, location: SubhutiSourceLocation): string {
                    return "ok";
                  }
                }

                class StaticCallEffectiveArgumentTypeProbe {
                  run(spreadElement: SpreadElement, cst: SubhutiCst): string {
                    return AstCreateUtils.createRestElement((spreadElement.argument() as Pattern), cst.getLocation());
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            if (!compiled.containsKey("StaticCallEffectiveArgumentTypeProbe")) {
                throw new IllegalStateException("Missing compiled static call probe class");
            }
            System.out.println("QinJvmStaticCallEffectiveArgumentTypeSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }
}
