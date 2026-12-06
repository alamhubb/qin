package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

/**
 * Proves a local alias to a generated Java SDK facade remains resolvable when
 * used as a declaration superclass.
 */
public final class QinDeclarationIrJavaSdkAliasSuperclassSmokeTestMain {
    private QinDeclarationIrJavaSdkAliasSuperclassSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String text = """
                import { __QinJavaLangEnum } from "@qin/java-sdk-js";

                const java_lang_Enum = __QinJavaLangEnum;

                class GeneratedEnum extends java_lang_Enum {
                  constructor(description) {
                    super();
                    this.description = description;
                  }

                  getDescription() {
                    return this.description;
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(text);
        if (program.classDeclarations().size() != 1) {
            throw new IllegalStateException("Expected one class declaration, got "
                    + program.classDeclarations().size());
        }
        QinIrClassDeclaration declaration = program.classDeclarations().get(0);
        if (!"java.lang.Enum".equals(declaration.superType().binaryName())) {
            throw new IllegalStateException("Unexpected alias superclass: " + declaration.superType());
        }

        System.out.println("QinDeclarationIrJavaSdkAliasSuperclassSmokeTestMain passed.");
    }
}
