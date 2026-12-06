package com.qin.parser;

import com.subhuti.struct.SubhutiCst;

/**
 * Focused smoke for generated-package JavaScript regex literal shapes used by
 * {@code @qin/java-sdk-js/core/runtime.js}.
 */
public final class QinParserRegularExpressionLiteralSmokeTestMain {
    private QinParserRegularExpressionLiteralSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                const jsSource = String(source).replace(/\\Q([\\s\\S]*?)\\E/g, (_match, literal) => {
                  return literal.replace(/[.*+?^${}()|[\\]\\\\]/g, "\\\\$&");
                });
                if (/\\[pP]\\{/.test(jsSource)) {
                  jsSource;
                }
                """;
        QinParserFacade facade = new QinParserFacade();
        SubhutiCst cst = facade.createProgramCst(source);
        int regexCount = countByName(cst, "RegularExpressionLiteral");
        if (regexCount < 3) {
            throw new IllegalStateException("Expected at least 3 regex literal CST nodes, got " + regexCount);
        }
        System.out.println("QinParserRegularExpressionLiteralSmokeTestMain passed.");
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
