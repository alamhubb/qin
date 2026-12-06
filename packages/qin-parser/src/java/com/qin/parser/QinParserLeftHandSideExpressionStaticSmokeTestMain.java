package com.qin.parser;

import com.subhuti.struct.SubhutiCst;

/**
 * Focused smoke for ordinary member-access left-hand-side expressions in the
 * generated parser package runtime support sources. These shapes must not be
 * admitted as optional-chain expressions unless a real {@code ?.} chain exists
 * inside the current expression boundary.
 */
public final class QinParserLeftHandSideExpressionStaticSmokeTestMain {
    private QinParserLeftHandSideExpressionStaticSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                function mirror(value) {
                  return value instanceof Error
                    && (ctorName === "Error" || (value.name === ctorName || value.constructor?.name === ctorName));
                }
                function fields(value) {
                  return (typeof value.getLine === "function" || typeof value.line === "function")
                    && (typeof value.getColumn === "function" || typeof value.column === "function")
                    && (typeof value.getIndex === "function" || typeof value.index === "function");
                }
                """;
        QinParserFacade facade = new QinParserFacade();
        SubhutiCst cst = facade.createProgramCst(source);
        int memberExpressionCount = countByName(cst, "MemberExpression");
        if (memberExpressionCount < 6) {
            throw new IllegalStateException(
                    "Expected ordinary member expressions in focused runtime shape, got "
                            + memberExpressionCount);
        }
        System.out.println("QinParserLeftHandSideExpressionStaticSmokeTestMain passed.");
    }

    private static int countByName(SubhutiCst cst, String name) {
        if (cst == null) {
            return 0;
        }
        int count = name.equals(cst.getName()) ? 1 : 0;
        if (cst.getChildren() == null) {
            return count;
        }
        for (SubhutiCst child : cst.getChildren()) {
            count += countByName(child, name);
        }
        return count;
    }
}
