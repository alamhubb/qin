package com.qin.parser;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Parses the generated SubhutiGastCallsiteAnalysis TypeScript module as a single-file parser boundary.
 */
public final class QinParserGeneratedSubhutiGastCallsiteAnalysisSmokeTestMain {
    private QinParserGeneratedSubhutiGastCallsiteAnalysisSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourcePath = findQinRoot().resolve(
                "packages/qin-language/generated/qin-parser-ts/com/subhuti/parser/SubhutiGastCallsiteAnalysis.ts");
        String source = Files.readString(sourcePath);
        QinParsedSource parsed = new QinParserFacade().parseSource(source);
        if (!parsed.hasProgram()) {
            throw new AssertionError("Expected generated SubhutiGastCallsiteAnalysis.ts to parse");
        }
        System.out.println("QinParserGeneratedSubhutiGastCallsiteAnalysisSmokeTestMain OK");
    }

    private static Path findQinRoot() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null) {
            if (Files.exists(current.resolve("qin.bat"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Unable to locate qin root from " + Path.of("").toAbsolutePath());
    }
}
