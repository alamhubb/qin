package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves a Record value whose element type is an array is still lowered as a
 * map/object return value, not as an outer Object[] return.
 */
public final class QinDeclarationIrRecordValueArrayReturnTypeSmokeTestMain {
    private QinDeclarationIrRecordValueArrayReturnTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class ConfigLookup {
                  static get classGroup(): Record<string, string[]> | undefined {
                    return {
                      click: ["hover", "active"],
                      ddClick: ["click", "colorRed"]
                    }
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "ConfigLookup".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing ConfigLookup declaration"));
        QinIrMethodDeclaration getter = declaration.methods().stream()
                .filter(method -> "classGroup".equals(method.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing classGroup getter"));

        String binaryName = getter.returnType().binaryName();
        if (!"java.util.Map".equals(binaryName)) {
            throw new IllegalStateException("Expected classGroup return type java.util.Map, got: "
                    + getter.returnType());
        }

        System.out.println("QinDeclarationIrRecordValueArrayReturnTypeSmokeTestMain passed.");
    }
}
