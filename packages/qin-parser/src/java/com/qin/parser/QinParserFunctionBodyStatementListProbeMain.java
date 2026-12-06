package com.qin.parser;

import com.slime.parser.base.SlimeJavascriptParserBase.ExpressionParams;
import com.slime.parser.base.SlimeJavascriptParserBase.StatementParams;

import java.lang.reflect.Method;

/**
 * Focused parser-layer probe for function-body statement-list admission.
 * This keeps wrapper/member-chain failures pinned to the first grammar boundary
 * that rejects an ordinary expression statement.
 */
public final class QinParserFunctionBodyStatementListProbeMain {
    private QinParserFunctionBodyStatementListProbeMain() {
    }

    public static void main(String[] args) {
        String source = "this.__entries.clear();";
        QinParserStaticEnhanced inspectingParser = new QinParserStaticEnhanced(source);
        if (!canStartExpressionStatementProbe(inspectingParser, new StatementParams(false, false, true))) {
            throw new IllegalStateException("canStartExpressionStatement unexpectedly rejected `"
                + source + "` token=" + tokenNameAtProbe(inspectingParser, 1));
        }
        assertRuleParses("Expression", "this.__entries.clear()", parser ->
            parser.Expression(new ExpressionParams(true, false, true)));
        assertRuleParses("ExpressionStatement", source, parser ->
            parser.ExpressionStatement(new StatementParams(false, false, true)));
        assertRuleParses("Statement", source, parser ->
            parser.Statement(new StatementParams(false, false, true)));
        assertRuleParses("StatementListItem", source, parser ->
            parser.StatementListItem(new StatementParams(false, false, true)));
        assertRuleParses("StatementList", source, parser ->
            parser.StatementList(new StatementParams(false, false, true)));
        assertRuleParses("FunctionStatementList", source, parser ->
            parser.FunctionStatementList(new ExpressionParams(false, false, true)));
        System.out.println("QinParserFunctionBodyStatementListProbeMain OK");
    }

    private static void assertRuleParses(
        String label,
        String source,
        ParserRuleInvocation invocation
    ) {
        QinParserStaticEnhanced parser = new QinParserStaticEnhanced(source);
        invocation.parse(parser);
        if (parser.isParserFail() || parser.getCurrentIndex() != source.length()) {
            throw new IllegalStateException(label + " failed for `" + source + "`"
                + " fail=" + parser.isParserFail()
                + " index=" + parser.getCurrentIndex()
                + " error=" + parser.getErrorInfo()
                + " stats=" + parser.getCoreProfileStats()
                + " plan=" + parser.getRuntimePlanReport());
        }
    }

    @FunctionalInterface
    private interface ParserRuleInvocation {
        void parse(QinParserStaticEnhanced parser);
    }

    private static boolean canStartExpressionStatementProbe(
        QinParserStaticEnhanced parser,
        StatementParams params
    ) {
        try {
            Method method = findMethod(parser.getClass(), "canStartExpressionStatement", StatementParams.class);
            method.setAccessible(true);
            return (boolean) method.invoke(parser, params);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("canStartExpressionStatement probe failed", exception);
        }
    }

    private static String tokenNameAtProbe(QinParserStaticEnhanced parser, int offset) {
        try {
            Method method = findMethod(parser.getClass(), "tokenNameAt", int.class);
            method.setAccessible(true);
            return (String) method.invoke(parser, offset);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("tokenNameAt probe failed", exception);
        }
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameterTypes)
        throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredMethod(name, parameterTypes);
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(name);
    }
}
