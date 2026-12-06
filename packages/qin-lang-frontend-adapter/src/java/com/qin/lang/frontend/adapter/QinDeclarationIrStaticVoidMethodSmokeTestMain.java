package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

public final class QinDeclarationIrStaticVoidMethodSmokeTestMain {
    private QinDeclarationIrStaticVoidMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        QinIrProgram program = new QinFrontendLowerer().lowerSource("""
                export class StaticVoidProbe {
                  static touch(): void {
                    return StaticVoidProbe.touch();
                  }
                }
                """);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "StaticVoidProbe".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing StaticVoidProbe class"));
        if (declaration.methods().stream().noneMatch(method ->
                "touch".equals(method.name()) && method.staticMethod() && method.parameters().isEmpty())) {
            throw new IllegalStateException("Missing static void touch method: " + declaration.methods());
        }
        System.out.println("QinDeclarationIrStaticVoidMethodSmokeTestMain passed.");
    }
}
