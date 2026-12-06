package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a typed top-level singleton initialized with a local declaration class
 * remains static enough for bridge methods to call through it.
 */
public final class QinDeclarationIrTypedSingletonStaticBridgeSmokeTestMain {
    private QinDeclarationIrTypedSingletonStaticBridgeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String text = """
                const ImportedBase = __qin_export_get__(__qesm_m1_e_ImportedBase)

                class SlimeCstToAst extends ImportedBase {
                  constructor() {
                    super()
                  }
                }

                var singleton: SlimeCstToAst = new SlimeCstToAst()

                class BridgeUtils {
                  static resetState(): void {
                    return singleton.resetState()
                  }
                }
                """;

        QinFrontendLowerer lowerer = new QinFrontendLowerer();
        String astText = lowerer.parseAst(text);
        QinIrProgram program = lowerer.lowerSource(
                text,
                Map.of("__qesm_m1_e_ImportedBase", "com_example_ImportedBase"));
        QinIrConstDeclaration singleton = program.declarations().stream()
                .filter(declaration -> "singleton".equals(declaration.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing singleton declaration"));
        if (!(singleton.initializer() instanceof QinIrJavaNewExpression javaNewExpression)) {
            throw new IllegalStateException("Expected singleton initializer to lower to Java new, got: "
                    + singleton.initializer().getClass().getSimpleName()
                    + "; ast=" + astText);
        }
        if (!"SlimeCstToAst".equals(javaNewExpression.ownerBinaryName())) {
            throw new IllegalStateException("Unexpected singleton constructor owner: "
                    + javaNewExpression.ownerBinaryName());
        }

        QinIrClassDeclaration bridge = program.classDeclarations().stream()
                .filter(declaration -> "BridgeUtils".equals(declaration.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing BridgeUtils class"));
        QinIrMethodDeclaration resetState = bridge.methods().stream()
                .filter(method -> "resetState".equals(method.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing BridgeUtils.resetState; methods="
                        + bridge.methods()));
        if (!resetState.staticMethod()) {
            throw new IllegalStateException("BridgeUtils.resetState must stay static");
        }
        if (!(resetState.returnExpression() instanceof QinIrInstanceMethodCallExpression callExpression)) {
            throw new IllegalStateException("Expected resetState to lower to instance method call, got: "
                    + resetState.returnExpression());
        }
        if (!"SlimeCstToAst".equals(callExpression.ownerBinaryName())) {
            throw new IllegalStateException("Unexpected resetState owner: " + callExpression.ownerBinaryName());
        }

        System.out.println("QinDeclarationIrTypedSingletonStaticBridgeSmokeTestMain OK");
    }
}
