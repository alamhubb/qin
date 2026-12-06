package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIfStatement;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves a generated zero-argument block IIFE in return position preserves
 * statement control flow instead of collapsing a branch body to null.
 */
public final class QinJvmStaticIifeBlockReturnSmokeTestMain {
    private QinJvmStaticIifeBlockReturnSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                class StaticIifeBlockReturnProbe {
                  static pick(kind: string): string {
                    return (() => {
                      const __switch_discriminant = kind
                      if (__qin_binary__("===", __switch_discriminant, "A")) {
                        return "A"
                      } else if (__qin_binary__("===", __switch_discriminant, "B")) {
                        let nodeCount = 2
                        let result = "B"
                        for (let node = 0; __qin_binary__("<", node, nodeCount); node++) {
                          result = "LLK"
                        }
                        return result
                      }
                      return "Z"
                    })()
                  }
                }
                """;

        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "StaticIifeBlockReturnProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing probe class"));
            var pick = declaration.methods().stream()
                    .filter(candidate -> "pick".equals(candidate.name()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing pick method"));
            if (pick.returnExpression() != null) {
                throw new IllegalStateException("Static block IIFE should lower to statement body");
            }
            if (pick.bodyStatements().stream().noneMatch(QinIrLocalDeclarationStatement.class::isInstance)
                    || pick.bodyStatements().stream().noneMatch(QinIrIfStatement.class::isInstance)) {
                throw new IllegalStateException("Static block IIFE did not inline local/if statement body: "
                        + pick.bodyStatements());
            }

            byte[] classBytes = new QinJvmDeclarationClassEmitter()
                    .compileSingleClass(program, "StaticIifeBlockReturnProbe");
            Class<?> defined = new ByteArrayClassLoader().define("StaticIifeBlockReturnProbe", classBytes);
            Object a = defined.getDeclaredMethod("pick", String.class).invoke(null, "A");
            Object b = defined.getDeclaredMethod("pick", String.class).invoke(null, "B");
            Object z = defined.getDeclaredMethod("pick", String.class).invoke(null, "X");
            if (!"A".equals(a) || !"LLK".equals(b) || !"Z".equals(z)) {
                throw new IllegalStateException("Unexpected static IIFE results: " + a + ", " + b + ", " + z);
            }
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }

        System.out.println("QinJvmStaticIifeBlockReturnSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
