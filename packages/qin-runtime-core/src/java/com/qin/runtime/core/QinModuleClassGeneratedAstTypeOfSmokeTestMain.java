package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinModuleClassGeneratedAstTypeOfSmokeTestMain {
    private QinModuleClassGeneratedAstTypeOfSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-generated-ast-type-of-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                declare function __qin_ast_type_of__(node: any): any;

                class com_slime_ast_AstNodeType {
                  static LITERAL: any = new com_slime_ast_AstNodeType("LITERAL");
                  __qin_field_name: any = null;

                  constructor(name: any) {
                    this.__qin_field_name = name;
                  }

                  name(): any {
                    return this.__qin_field_name;
                  }
                }

                class com_slime_ast_nodes_expressions_Literal {
                  type(): any {
                    return com_slime_ast_AstNodeType.LITERAL;
                  }
                }

                const literal: any = new com_slime_ast_nodes_expressions_Literal();
                export const result = __qin_ast_type_of__(literal);
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassGeneratedAstTypeOfSmoke",
                "generated-ast-type-of");
        if (!"LITERAL".equals(String.valueOf(result))) {
            throw new IllegalStateException("Expected generated AST type, got: " + result);
        }

        Path packageRoot = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        Object packageResult = new QinJsPackageRunner().runModuleSource(packageRoot, """
                import { com_slime_ast_nodes_expressions_Literal as Literal } from "@qin/generated-qin-parser-ts/com/slime/ast/nodes/expressions/Literal";

                declare function __qin_ast_type_of__(node: any): any;

                const literal: any = new Literal("x", "\\"x\\"", null, null, null);
                "" + __qin_ast_type_of__(literal);
                """, "generated_package_ast_type_of");
        if (!"LITERAL".equals(String.valueOf(packageResult))) {
            throw new IllegalStateException("Expected package generated AST type, got: " + packageResult);
        }
        System.out.println("QinModuleClassGeneratedAstTypeOfSmokeTestMain " + result + " package=" + packageResult);
    }
}
