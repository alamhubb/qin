package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrSpreadArgumentExpression;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;

/** Proves standard runtime call arguments preserve SpreadElement as spread IR. */
public final class QinRuntimeSpreadArgumentLoweringSmokeTestMain {
    private QinRuntimeSpreadArgumentLoweringSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                const __qin_args = [1, 2, 3];
                const result = __QinJavaLangInteger.sum(...__qin_args.slice(0, 2));
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        boolean foundSpread = false;
        for (QinIrConstDeclaration declaration : program.declarations()) {
            foundSpread = foundSpread || containsSpreadArgument(declaration.initializer());
        }
        if (!foundSpread) {
            throw new IllegalStateException("Expected runtime call argument spread to lower to QinIrSpreadArgumentExpression");
        }
        System.out.println("QinRuntimeSpreadArgumentLoweringSmokeTestMain OK");
    }

    private static boolean containsSpreadArgument(QinIrExpression expression) {
        if (expression instanceof QinIrSpreadArgumentExpression) {
            return true;
        }
        if (expression instanceof QinIrBuiltinCallExpression builtinCallExpression) {
            return builtinCallExpression.arguments().stream().anyMatch(QinRuntimeSpreadArgumentLoweringSmokeTestMain::containsSpreadArgument);
        }
        if (expression instanceof QinIrInstanceMethodCallExpression instanceMethodCallExpression) {
            return containsSpreadArgument(instanceMethodCallExpression.receiver())
                    || instanceMethodCallExpression.arguments().stream().anyMatch(QinRuntimeSpreadArgumentLoweringSmokeTestMain::containsSpreadArgument);
        }
        if (expression instanceof QinIrStaticMethodCallExpression staticMethodCallExpression) {
            return staticMethodCallExpression.arguments().stream().anyMatch(QinRuntimeSpreadArgumentLoweringSmokeTestMain::containsSpreadArgument);
        }
        return false;
    }
}
