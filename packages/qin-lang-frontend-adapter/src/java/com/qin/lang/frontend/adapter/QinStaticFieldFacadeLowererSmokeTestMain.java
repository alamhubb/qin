package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;

/**
 * Proves a generated Java-style class that cannot lower all methods still
 * contributes its static fields as a declaration facade for nested classes.
 */
public final class QinStaticFieldFacadeLowererSmokeTestMain {
    private QinStaticFieldFacadeLowererSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class com_example_LookaheadPlan {
                  static __qin_field_NO_MATCH: number | null = null as any;
                  select(token: any): any {
                    throw new Error("Abstract Java method is not implemented: select");
                  }
                }
                """;
        QinIrClassDeclaration declaration = new QinFrontendLowerer()
                .lowerSource(source)
                .classDeclarations()
                .stream()
                .filter(candidate -> "com_example_LookaheadPlan".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Static field facade class was not lowered"));
        if (declaration.fields().stream().noneMatch(field ->
                field.staticField() && "__qin_field_NO_MATCH".equals(field.name()))) {
            throw new IllegalStateException("Static facade did not preserve __qin_field_NO_MATCH");
        }
        System.out.println("QinStaticFieldFacadeLowererSmokeTestMain passed.");
    }
}
