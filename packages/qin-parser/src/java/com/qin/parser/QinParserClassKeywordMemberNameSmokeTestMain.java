package com.qin.parser;

/** Focused parser smoke for static Java-generated member names in class bodies. */
public final class QinParserClassKeywordMemberNameSmokeTestMain {
    private QinParserClassKeywordMemberNameSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinParsedSource parsed = new QinParserFacade().parseSource("""
            class X {
              await(): any { return false; }
              arguments(): any { return []; }
            }
            """);
        if (!parsed.hasProgram()) {
            throw new AssertionError("class keyword member names should parse through QinParserFacade");
        }
        System.out.println("QinParserClassKeywordMemberNameSmokeTestMain OK");
    }
}
