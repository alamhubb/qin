package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves generated TS self-method calls such as this.toDetailedString() stay
 * on fixed declaration method dispatch.
 */
public final class QinJvmGeneratedTsParsingErrorSelfMethodSmokeTestMain {
    private QinJvmGeneratedTsParsingErrorSelfMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path sourcePath = Path.of(
                "packages",
                "qin-language",
                "generated",
                "qin-parser-ts",
                "com",
                "subhuti",
                "error",
                "ParsingError.ts");
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            String source = Files.readString(sourcePath, StandardCharsets.UTF_8);
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            if (!compiled.containsKey("com_subhuti_error_ParsingError")) {
                throw new IllegalStateException("Missing compiled ParsingError class");
            }
            System.out.println("QinJvmGeneratedTsParsingErrorSelfMethodSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
    }
}
