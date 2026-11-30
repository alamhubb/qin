package com.qin.debug.lsp;

import com.intellij.lang.cacheBuilder.DefaultWordsScanner;
import com.intellij.lang.cacheBuilder.WordsScanner;
import com.intellij.lang.findUsages.FindUsagesProvider;
import com.intellij.psi.PsiElement;
import com.intellij.psi.tree.TokenSet;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class QinFindUsagesProvider implements FindUsagesProvider {
    @Override
    public @NotNull WordsScanner getWordsScanner() {
        return new DefaultWordsScanner(new QinLexer(),
                TokenSet.create(QinTokenTypes.IDENTIFIER, QinTokenTypes.CLASS_NAME,
                        QinTokenTypes.FUNCTION_IDENTIFIER, QinTokenTypes.MEMBER_IDENTIFIER),
                TokenSet.create(QinTokenTypes.LINE_COMMENT, QinTokenTypes.BLOCK_COMMENT),
                TokenSet.create(QinTokenTypes.STRING));
    }

    @Override
    public boolean canFindUsagesFor(@NotNull PsiElement element) {
        return element instanceof QinNamedPsiElement named && named.getName() != null;
    }

    @Override
    public @Nullable String getHelpId(@NotNull PsiElement element) {
        return null;
    }

    @Override
    public @NotNull String getType(@NotNull PsiElement element) {
        return switch (element) {
            case QinMethodNamePsiElement ignored -> "method";
            case QinFieldNamePsiElement ignored -> "field";
            case QinImportAliasNamePsiElement ignored -> "import alias";
            default -> "Qin declaration";
        };
    }

    @Override
    public @NotNull String getDescriptiveName(@NotNull PsiElement element) {
        return element instanceof QinNamedPsiElement named && named.getName() != null
                ? named.getName() : QinPsiTree.elementText(element);
    }

    @Override
    public @NotNull String getNodeText(@NotNull PsiElement element, boolean useFullName) {
        return getDescriptiveName(element);
    }
}
