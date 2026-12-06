package com.qin.runtime.core;

import com.slime.parser.SlimeJavascriptParser;
import com.qin.parser.QinParser;
import com.subhuti.struct.SubhutiCst;

public final class QinCallArgumentCstProbeMain {
    private QinCallArgumentCstProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                const echo = {};
                echo.echo("ok");
                """;
        QinParser parser = new QinParser(source.trim());
        SubhutiCst cst = parser.Program(SlimeJavascriptParser.SourceType.MODULE);
        if (cst == null) {
            cst = parser.getCst();
        }
        printArguments(cst, 0);
    }

    private static void printArguments(SubhutiCst cst, int depth) {
        if (cst == null) {
            return;
        }
        String name = cst.getName();
        if ("Arguments".equals(name) || "ArgumentList".equals(name) || depth > 0) {
            System.out.println(" ".repeat(depth * 2) + name + " value=" + printable(cst.getValue()));
            if (depth >= 5) {
                return;
            }
        }
        if (cst.getChildren() == null) {
            return;
        }
        int childDepth = "Arguments".equals(name) || "ArgumentList".equals(name) || depth > 0
                ? depth + 1
                : 0;
        for (SubhutiCst child : cst.getChildren()) {
            printArguments(child, childDepth);
        }
    }

    private static String printable(String value) {
        return value == null ? "<null>" : "\"" + value.replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }
}
