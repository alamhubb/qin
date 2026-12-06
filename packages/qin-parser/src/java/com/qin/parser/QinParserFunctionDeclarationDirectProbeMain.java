package com.qin.parser;

import com.slime.parser.base.SlimeJavascriptParserBase.DeclarationParams;
import com.slime.parser.base.SlimeJavascriptParserBase.StatementParams;
import com.subhuti.struct.SubhutiMatchToken;

/**
 * Focused probe for the generated/static FunctionDeclaration wrapper. It keeps
 * diagnosis at the rule boundary before broad Qin wrapper corpus validation.
 */
public final class QinParserFunctionDeclarationDirectProbeMain {
    private QinParserFunctionDeclarationDirectProbeMain() {
    }

    public static void main(String[] args) {
        assertFunctionDeclarationParses("empty body", "function f(value) {}");
        assertStatementListParses("return statement list", "return 1;");
        assertFunctionStatementListParses("return function statement list", "return 1;");
        assertFunctionDeclarationParses("return nested member-call body", """
                function f(value) {
                  return Uint8Array.from(value.map((item) => Number(item)));
                }
                """);
        assertFunctionDeclarationParses("return new expression member-call body", """
                function f(value) {
                  return new TextEncoder().encode(value);
                }
                """);
        System.out.println("QinParserFunctionDeclarationDirectProbeMain OK");
    }

    private static void assertFunctionStatementListParses(String label, String source) {
        QinParser parser = QinParserStaticEnhanced.create(source);
        parser.cache(true);
        parser.FunctionStatementList(new com.slime.parser.base.SlimeJavascriptParserBase.ExpressionParams(false, false, false));
        SubhutiMatchToken token = parser.getCurToken();
        if (parser.isParserFail()) {
            throw new IllegalStateException("FunctionStatementList failed for " + label + " at index="
                + parser.currentTokenIndex() + " token=" + describe(token)
                + " error=" + parser.getErrorInfo()
                + " firstStaticFailure=" + parser.getFirstStaticFailureReport()
                + " furthestStaticFailure=" + parser.getFurthestStaticFailureReport()
                + " lastNoMatch=" + parser.getLastStaticNoMatchReport()
                + " activeStatic=" + parser.getActiveStaticRuleReport()
                + " stats=" + parser.getOrPredictionStats());
        }
        if (token != null && !token.isEof()) {
            throw new IllegalStateException("FunctionStatementList did not consume full source for "
                + label + ", index="
                + parser.currentTokenIndex() + " token=" + describe(token)
                + " firstStaticFailure=" + parser.getFirstStaticFailureReport()
                + " furthestStaticFailure=" + parser.getFurthestStaticFailureReport()
                + " lastNoMatch=" + parser.getLastStaticNoMatchReport()
                + " activeStatic=" + parser.getActiveStaticRuleReport()
                + " stats=" + parser.getOrPredictionStats());
        }
    }

    private static void assertStatementListParses(String label, String source) {
        QinParser parser = QinParserStaticEnhanced.create(source);
        parser.cache(true);
        parser.StatementList(new StatementParams(false, false, true));
        SubhutiMatchToken token = parser.getCurToken();
        if (parser.isParserFail()) {
            throw new IllegalStateException("StatementList failed for " + label + " at index="
                + parser.currentTokenIndex() + " token=" + describe(token)
                + " error=" + parser.getErrorInfo()
                + " firstStaticFailure=" + parser.getFirstStaticFailureReport()
                + " furthestStaticFailure=" + parser.getFurthestStaticFailureReport()
                + " lastNoMatch=" + parser.getLastStaticNoMatchReport()
                + " activeStatic=" + parser.getActiveStaticRuleReport()
                + " stats=" + parser.getOrPredictionStats());
        }
        if (token != null && !token.isEof()) {
            throw new IllegalStateException("StatementList did not consume full source for "
                + label + ", index="
                + parser.currentTokenIndex() + " token=" + describe(token)
                + " firstStaticFailure=" + parser.getFirstStaticFailureReport()
                + " furthestStaticFailure=" + parser.getFurthestStaticFailureReport()
                + " lastNoMatch=" + parser.getLastStaticNoMatchReport()
                + " activeStatic=" + parser.getActiveStaticRuleReport()
                + " stats=" + parser.getOrPredictionStats());
        }
    }

    private static void assertFunctionDeclarationParses(String label, String source) {
        QinParser parser = QinParserStaticEnhanced.create(source);
        parser.cache(true);
        parser.FunctionDeclaration(new DeclarationParams(false, false, false));
        SubhutiMatchToken token = parser.getCurToken();
        if (parser.isParserFail()) {
            throw new IllegalStateException("FunctionDeclaration failed for " + label + " at index="
                + parser.currentTokenIndex() + " token=" + describe(token)
                + " error=" + parser.getErrorInfo()
                + " firstStaticFailure=" + parser.getFirstStaticFailureReport()
                + " furthestStaticFailure=" + parser.getFurthestStaticFailureReport()
                + " lastNoMatch=" + parser.getLastStaticNoMatchReport()
                + " activeStatic=" + parser.getActiveStaticRuleReport()
                + " stats=" + parser.getOrPredictionStats());
        }
        if (token != null && !token.isEof()) {
            throw new IllegalStateException("FunctionDeclaration did not consume full declaration for "
                + label + ", index="
                + parser.currentTokenIndex() + " token=" + describe(token)
                + " stats=" + parser.getOrPredictionStats());
        }
    }

    private static String describe(SubhutiMatchToken token) {
        if (token == null) {
            return "<null>";
        }
        return token.getTokenName() + "(" + token.getTokenValue() + ")";
    }
}
