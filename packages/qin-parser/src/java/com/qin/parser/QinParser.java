package com.qin.parser;

import com.slime.parser.SlimeParser;
import com.subhuti.parser.SubhutiRule;
import com.subhuti.parser.SubhutiDecisionPredicate;
import com.subhuti.parser.SubhutiStaticGrammarSource;

import static com.subhuti.parser.SubhutiCompileOnlyDsl.Many;
import static com.subhuti.parser.SubhutiCompileOnlyDsl.Option;
import static com.subhuti.parser.SubhutiCompileOnlyDsl.Or;
import static com.subhuti.parser.SubhutiCompileOnlyDsl.gate;

/**
 * Qin parser entry built on top of Slime's TypeScript-capable parser layer.
 */
@SubhutiStaticGrammarSource
public class QinParser extends SlimeParser {
    public QinParser(String sourceCode) {
        super(sourceCode);
    }

    @Override
    @SubhutiRule
    public void ShortCircuitExpression(ExpressionParams params) {
        if (false) {
            if (coalesceExpressionAhead()) CoalesceExpression(params);
            else LogicalORExpression(params);
            return;
        }
        super.ShortCircuitExpression(params);
    }

    @SubhutiDecisionPredicate(binding = "javascript.hasTopLevelNullishOperatorAhead")
    protected boolean coalesceExpressionAhead() {
        int parentheses = 0;
        int brackets = 0;
        int braces = 0;
        for (int offset = 1; ; offset++) {
            String token = tokenNameAt(offset);
            if (token == null) return false;
            if (parentheses == 0 && brackets == 0 && braces == 0) {
                if ("NullishCoalescing".equals(token)) return true;
                if ("Question".equals(token) || "Comma".equals(token) || "Semicolon".equals(token)
                        || "RParen".equals(token) || "RBracket".equals(token) || "RBrace".equals(token)) {
                    return false;
                }
            }
            if ("LParen".equals(token)) parentheses++;
            else if ("RParen".equals(token)) {
                if (parentheses == 0) return false;
                parentheses--;
            } else if ("LBracket".equals(token)) brackets++;
            else if ("RBracket".equals(token)) {
                if (brackets == 0) return false;
                brackets--;
            } else if ("LBrace".equals(token)) braces++;
            else if ("RBrace".equals(token)) {
                if (braces == 0) return false;
                braces--;
            }
        }
    }

    /**
     * Qin-owned module entry.
     */
    public void QinModule(SourceType sourceType) {
        Program(sourceType);
    }

    /**
     * Qin object declaration:
     *
     * <pre>
     * object Store { value = 1 }
     * </pre>
     *
     * The body intentionally reuses the TypeScript class tail grammar.
     */
    @SubhutiRule public void QinObjectDeclaration(DeclarationParams params) {
        if (false) {
            Option(() -> TSDecorators());
            QinObjectDeclarationBody(params);
            return;
        }
        OptionalTSDecorators();
        QinObjectDeclarationBody(params);
    }

    @SubhutiRule public void QinObjectDeclarationBody(DeclarationParams params) {
        consumeIdentifierValue("object");
        QinObjectName();
        ClassTail(params);
    }

    @SubhutiRule public void QinObjectName() {
        if (false) {
            IdentifierName();
            return;
        }
        IdentifierName();
    }

    @Override
    @SubhutiRule public void BindingPropertyList(ExpressionParams params) {
        if (false) {
            BindingProperty(params);
            // The enclosing pattern owns a comma before a rest property or the closing brace.
            Many(gate(() -> "Comma".equals(tokenNameAt(1))
                    && !"Ellipsis".equals(tokenNameAt(2)) && !"RBrace".equals(tokenNameAt(2)), () -> {
                tokenConsumer.Comma();
                BindingProperty(params);
            }));
            return;
        }
        super.BindingPropertyList(params);
    }

    @Override
    @SubhutiRule public void Declaration(DeclarationParams params) {
        if (false) {
            Or(
                    gate(this::canStartQinObjectDeclaration, () -> QinObjectDeclaration(params)),
                    () -> super.Declaration(params)
            );
            return;
        }
        if (canStartQinObjectDeclaration()) {
            QinObjectDeclaration(params);
            return;
        }
        if (canStartTSInterfaceDeclaration()) {
            TSInterfaceDeclaration();
            return;
        }
        if (canStartTSTypeAliasDeclaration()) {
            TSTypeAliasDeclaration();
            return;
        }
        if (canStartTSEnumDeclaration()) {
            TSEnumDeclaration();
            return;
        }
        if (canStartTSModuleDeclaration()) {
            TSModuleDeclaration();
            return;
        }
        if (canStartTSDeclareStatement()) {
            TSDeclareStatement();
            return;
        }
        if (declarationStandardStart()) {
            StandardDeclaration(params);
            return;
        }
        setParseFail();
    }

    @Override
    @SubhutiRule public void StatementListItem(StatementParams params) {
        if (false) {
            Or(
                    gate(this::canStartQinObjectDeclaration, () ->
                            Declaration(new DeclarationParams(params.yield(), params.await(), false))),
                    gate(this::canStartDecoratedValueDeclaration, () -> DecoratedValueDeclaration(params)),
                    () -> super.StatementListItem(params)
            );
            return;
        }
        if (canStartQinObjectDeclaration()) {
            Declaration(new DeclarationParams(params.yield(), params.await(), false));
            return;
        }
        if (canStartDecoratedValueDeclaration()) {
            DecoratedValueDeclaration(params);
            return;
        }
        super.StatementListItem(params);
    }

    @SubhutiRule public void DecoratedValueDeclaration(StatementParams params) {
        if (false) {
            TSDecorators();
            Or(
                    gate(() -> "Var".equals(tokenNameAt(1)), () -> VariableStatement(params)),
                    () -> Declaration(new DeclarationParams(params.yield(), params.await(), false))
            );
            return;
        }
        TSDecorators();
        if ("Var".equals(tokenNameAt(1))) {
            VariableStatement(params);
            return;
        }
        Declaration(new DeclarationParams(params.yield(), params.await(), false));
    }

    @SubhutiRule public void DecoratedValueExportDeclaration() {
        if (false) {
            TSDecorators();
            tokenConsumer.Export();
            Or(
                    gate(() -> "Default".equals(tokenNameAt(1)), () -> {
                        tokenConsumer.Default();
                        AssignmentExpression(new ExpressionParams(true, false, true, false));
                        SemicolonASI();
                    }),
                    gate(() -> "Var".equals(tokenNameAt(1)), () -> VariableStatement(new StatementParams(false, true, false))),
                    () -> Declaration(new DeclarationParams(false, true, false))
            );
            return;
        }
        TSDecorators();
        tokenConsumer.Export();
        if ("Default".equals(tokenNameAt(1))) {
            tokenConsumer.Default();
            AssignmentExpression(new ExpressionParams(true, false, true, false));
            SemicolonASI();
            return;
        }
        if ("Var".equals(tokenNameAt(1))) {
            VariableStatement(new StatementParams(false, true, false));
            return;
        }
        Declaration(new DeclarationParams(false, true, false));
    }

    @SubhutiDecisionPredicate
    protected boolean canStartDecoratedValueDeclaration() {
        return canStartDecoratedValueDeclarationAt(1);
    }

    @SubhutiDecisionPredicate
    protected boolean canStartDecoratedValueDeclarationAt(int lookaheadOffset) {
        int after = skipDecoratorsAt(lookaheadOffset);
        if (after < 0) return false;
        return isDecoratedValueDeclarationTargetAt(after);
    }

    @SubhutiDecisionPredicate
    protected boolean isDecoratedValueDeclarationTargetAt(int offset) {
        String tok = tokenNameAt(offset);
        if ("Const".equals(tok) || "Let".equals(tok) || "Var".equals(tok) || "Function".equals(tok)) {
            return true;
        }
        if (matchIdentifierValue("let", offset)) {
            return true;
        }
        if (matchIdentifierValue("async", offset)
                && "Function".equals(tokenNameAt(offset + 1))
                && !lineBreakBeforeTokenAt(offset + 1)) {
            return true;
        }
        return isAdditionalDecoratedTargetAt(offset);
    }

    @SubhutiDecisionPredicate
    protected boolean isAdditionalDecoratedTargetAt(int offset) {
        return false;
    }

    @SubhutiDecisionPredicate
    protected boolean canStartDecoratedValueExport() {
        int after = skipDecoratorsAt(1);
        if (after < 0 || !"Export".equals(tokenNameAt(after))) {
            return false;
        }
        int target = after + 1;
        if ("Default".equals(tokenNameAt(target))) {
            int defTarget = target + 1;
            String next = tokenNameAt(defTarget);
            if ("Class".equals(next) || matchIdentifierValue("object", defTarget)) {
                return false;
            }
            if (matchIdentifierValue("abstract", defTarget) && "Class".equals(tokenNameAt(defTarget + 1))) {
                return false;
            }
            return true;
        }
        String next = tokenNameAt(target);
        if ("Class".equals(next) || matchIdentifierValue("object", target)) {
            return false;
        }
        if (matchIdentifierValue("abstract", target) && "Class".equals(tokenNameAt(target + 1))) {
            return false;
        }
        return true;
    }

    @SubhutiDecisionPredicate
    protected int skipDecoratorsAt(int startOffset) {
        int offset = startOffset;
        if (!"At".equals(tokenNameAt(offset))) {
            return -1;
        }
        while ("At".equals(tokenNameAt(offset))) {
            offset++;
            int depth = 0;
            boolean consumedTarget = false;
            for (; ; offset++) {
                String tok = tokenNameAt(offset);
                if (tok == null || "EOF".equals(tok)) {
                    return -1;
                }
                if ("LParen".equals(tok)
                        || ("LBracket".equals(tok) && (depth > 0 || !lineBreakBeforeTokenAt(offset)))
                        || ("LBrace".equals(tok) && depth > 0)) {
                    depth++;
                    consumedTarget = true;
                    continue;
                }
                if ("RParen".equals(tok) || "RBracket".equals(tok) || "RBrace".equals(tok)) {
                    if (depth == 0) {
                        return -1;
                    }
                    depth--;
                    continue;
                }
                if (depth > 0) {
                    continue;
                }
                if (consumedTarget && !"Dot".equals(tok) && !"Dot".equals(tokenNameAt(offset - 1))) {
                    break;
                }
                consumedTarget = true;
            }
        }
        return offset;
    }

    @SubhutiDecisionPredicate
    protected boolean canStartQinObjectDeclaration() {
        return canStartQinObjectDeclarationAt(1);
    }

    @SubhutiDecisionPredicate
    protected boolean canStartQinObjectDeclarationAt(int lookaheadOffset) {
        if (matchIdentifierValue("object", lookaheadOffset)) {
            return true;
        }
        if (!"At".equals(tokenNameAt(lookaheadOffset))) {
            return false;
        }
        return decoratedQinObjectDeclarationStart(lookaheadOffset);
    }

    @Override
    @SubhutiDecisionPredicate
    protected boolean canStartStatementListItemAt(int lookaheadOffset, StatementParams params) {
        return canStartQinObjectDeclarationAt(lookaheadOffset)
                || canStartDecoratedValueDeclarationAt(lookaheadOffset)
                || super.canStartStatementListItemAt(lookaheadOffset, params);
    }

    @SubhutiDecisionPredicate
    protected boolean decoratedQinObjectDeclarationStart(int lookaheadOffset) {
        int after = skipDecoratorsAt(lookaheadOffset);
        if (after < 0) {
            return false;
        }
        if (matchIdentifierValue("object", after)) {
            return true;
        }
        if ("Export".equals(tokenNameAt(after))) {
            if (matchIdentifierValue("object", after + 1)) {
                return true;
            }
            if ("Default".equals(tokenNameAt(after + 1)) && matchIdentifierValue("object", after + 2)) {
                return true;
            }
        }
        return false;
    }

    @Override
    @SubhutiRule public void ExportDeclaration() {
        if (false) {
            Or(
                    gate(() -> "At".equals(tokenNameAt(1)) && decoratedQinObjectDeclarationStart(1), () -> {
                        TSDecorators();
                        tokenConsumer.Export();
                        Or(
                            () -> {
                                tokenConsumer.Default();
                                QinObjectDeclarationBody(new DeclarationParams(false, true, true));
                            },
                            () -> QinObjectDeclarationBody(new DeclarationParams(false, true, false))
                        );
                    }),
                    gate(this::canStartDecoratedValueExport, this::DecoratedValueExportDeclaration),
                    gate(() -> "Export".equals(tokenNameAt(1)) && "Default".equals(tokenNameAt(2))
                            && canStartQinObjectDeclarationAt(3), () -> {
                        tokenConsumer.Export();
                        tokenConsumer.Default();
                        QinObjectDeclaration(new DeclarationParams(false, true, true));
                    }),
                    gate(() -> "Export".equals(tokenNameAt(1)) && canStartQinObjectDeclarationAt(2), () -> {
                        tokenConsumer.Export();
                        QinObjectDeclaration(new DeclarationParams(false, true, false));
                    }),
                    () -> super.ExportDeclaration()
            );
            return;
        }
        if ("At".equals(tokenNameAt(1)) && decoratedQinObjectDeclarationStart(1)) {
            TSDecorators();
            tokenConsumer.Export();
            if ("Default".equals(tokenNameAt(1))) {
                tokenConsumer.Default();
                QinObjectDeclarationBody(new DeclarationParams(false, true, true));
            } else {
                QinObjectDeclarationBody(new DeclarationParams(false, true, false));
            }
            return;
        }
        if (canStartDecoratedValueExport()) {
            DecoratedValueExportDeclaration();
            return;
        }
        if ("Export".equals(tokenNameAt(1)) && "Default".equals(tokenNameAt(2))
                && ("At".equals(tokenNameAt(3)) || matchIdentifierValue("object", 3))) {
            tokenConsumer.Export();
            tokenConsumer.Default();
            QinObjectDeclaration(new DeclarationParams(false, true, true));
            return;
        }
        if ("Export".equals(tokenNameAt(1))
                && ("At".equals(tokenNameAt(2)) || matchIdentifierValue("object", 2))) {
            tokenConsumer.Export();
            QinObjectDeclaration(new DeclarationParams(false, true, false));
            return;
        }
        super.ExportDeclaration();
    }
}
