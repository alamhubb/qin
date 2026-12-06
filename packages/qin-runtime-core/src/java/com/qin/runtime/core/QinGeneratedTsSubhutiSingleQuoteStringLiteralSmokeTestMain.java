package com.qin.runtime.core;

import java.nio.file.Path;
import java.util.Map;

public final class QinGeneratedTsSubhutiSingleQuoteStringLiteralSmokeTestMain {
    private QinGeneratedTsSubhutiSingleQuoteStringLiteralSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import { com_slime_token_JavaScriptTokens as JavaScriptTokens }
                  from "@qin/generated-qin-parser-ts/com/slime/token/JavaScriptTokens.ts";
                import { com_subhuti_lexer_SubhutiLexer as SubhutiLexer }
                  from "@qin/generated-qin-parser-ts/com/subhuti/lexer/SubhutiLexer.ts";
                import { com_subhuti_struct_LexerMode as LexerMode }
                  from "@qin/generated-qin-parser-ts/com/subhuti/struct/LexerMode.ts";

                const lexer = new SubhutiLexer(JavaScriptTokens.getTokens());
                const entry = lexer.readTokenAt("'x'", 0, 1, 1, LexerMode.DEFAULT_MODE, null);
                const token = entry == null ? null : entry.getToken();
                ({
                  tokenName: token == null ? null : token.getTokenName(),
                  tokenValue: token == null ? null : token.getTokenValue(),
                  nextIndex: entry == null ? null : entry.getNextCodeIndex(),
                  patternAttempts: lexer.getPatternMatchAttempts(),
                  candidateChecks: lexer.getCandidateTokenChecks()
                })
                """, "generated_ts_subhuti_single_quote_string_literal");
        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        if (!"StringLiteral".equals(map.get("tokenName")) || !"'x'".equals(map.get("tokenValue"))) {
            throw new IllegalStateException("Expected single quoted StringLiteral, got: "
                    + QinObjectJsonEncoder.toJson(map));
        }
        if (!Double.valueOf(3.0).equals(map.get("nextIndex"))) {
            throw new IllegalStateException("Expected token to advance to index 3, got: "
                    + QinObjectJsonEncoder.toJson(map));
        }
        System.out.println("QinGeneratedTsSubhutiSingleQuoteStringLiteralSmokeTestMain OK");
    }
}
