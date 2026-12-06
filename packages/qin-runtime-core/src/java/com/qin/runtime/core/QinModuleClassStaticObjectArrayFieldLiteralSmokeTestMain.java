package com.qin.runtime.core;

import java.nio.file.Path;

public final class QinModuleClassStaticObjectArrayFieldLiteralSmokeTestMain {
    private QinModuleClassStaticObjectArrayFieldLiteralSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        Object result = new QinJsPackageRunner().runModuleSource(root, """
                class StaticTokens {
                  static __qin_field_TOKENS: string[] | null = null as any;
                }

                StaticTokens.__qin_field_TOKENS = ["Delete", "Void", "Typeof"];
                const tokens = StaticTokens.__qin_field_TOKENS;
                [tokens.length, tokens[0], tokens.join("|")].join(":");
                """, "module_class_static_object_array_field_literal");
        if (!"3:Delete:Delete|Void|Typeof".equals(String.valueOf(result))) {
            throw new IllegalStateException("Unexpected static Object[] field literal result: " + result);
        }
        System.out.println("QinModuleClassStaticObjectArrayFieldLiteralSmokeTestMain OK");
    }
}
