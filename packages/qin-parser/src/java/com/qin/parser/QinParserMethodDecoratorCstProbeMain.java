package com.qin.parser;

import com.subhuti.struct.SubhutiCst;

public final class QinParserMethodDecoratorCstProbeMain {
    private QinParserMethodDecoratorCstProbeMain() {
    }

    public static void main(String[] args) {
        String source = """
                import { Subhuti, SubhutiRule } from "subhuti"

                @Subhuti
                class ProbeParser {
                  @SubhutiRule
                  Rule(): number {
                    return 1
                  }
                }
                """;
        SubhutiCst cst = new QinParserFacade().createProgramCst(source);
        System.out.println(cst.toTreeString());
    }
}
