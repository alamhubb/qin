package com.qin.parser;

/**
 * Proves generated static arrow-IIFE bodies may contain switch cases with block consequents.
 */
public final class QinParserArrowIifeSwitchCaseBlockSmokeTestMain {
    private QinParserArrowIifeSwitchCaseBlockSmokeTestMain() {
    }

    public static void main(String[] args) {
        QinParsedSource parsed = new QinParserFacade().parseSource("""
                class Probe {
                  analyze(kind: string): boolean {
                    let analysis: boolean = (() => {
                      switch (kind) {
                        case "terminal": {
                          return true
                        }
                        default: {
                          return false
                        }
                      }
                    })()
                    return analysis
                  }
                }
                """);
        if (!parsed.hasProgram()) {
            throw new AssertionError("Expected arrow-IIFE switch case block syntax to parse");
        }
        QinParsedSource generatedShape = new QinParserFacade().parseSource("""
                class Probe {
                  analyze(node: any): com_subhuti_parser_SubhutiGastCallsiteAnalysis$PathAnalysis {
                    let analysis: com_subhuti_parser_SubhutiGastCallsiteAnalysis$PathAnalysis = (() => {
                      switch (node.kind()) {
                        case com_subhuti_parser_SubhutiGastNode$Kind.__qin_field_TERMINAL: {
                          return com_subhuti_parser_SubhutiGastCallsiteAnalysis$PathAnalysis.dynamicResult()
                        }
                        default: {
                          return com_subhuti_parser_SubhutiGastCallsiteAnalysis$PathAnalysis.dynamicResult()
                        }
                      }
                    })()
                    return analysis
                  }
                }
                """);
        if (!generatedShape.hasProgram()) {
            throw new AssertionError("Expected generated arrow-IIFE switch shape to parse");
        }
        QinParsedSource nestedGenericReturn = new QinParserFacade().parseSource("""
                class Probe {
                  tokenSequences(): __QinJavaUtilList<__QinJavaUtilList<string>> {
                    return null
                  }
                }
                """);
        if (!nestedGenericReturn.hasProgram()) {
            throw new AssertionError("Expected nested generic method return type to parse");
        }
        System.out.println("QinParserArrowIifeSwitchCaseBlockSmokeTestMain OK");
    }
}
