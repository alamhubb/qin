package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Generated Java-to-TS interfaces may mirror a host Java interface name, but
 * when the return type also has a generated module-class declaration, the JVM
 * signature must keep the generated type instead of casting across classloaders
 * to the host class.
 */
public final class QinModuleClassGeneratedInterfaceReturnAliasSmokeTestMain {
    private QinModuleClassGeneratedInterfaceReturnAliasSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-generated-interface-return-alias-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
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

                class com_slime_ast_AstNode {
                  type(): any {
                    throw new Error("abstract");
                  }
                }
                com_slime_ast_AstNode.__qin_java_interface = true;

                class com_slime_ast_nodes_expressions_Literal {
                  type(): any {
                    return com_slime_ast_AstNodeType.LITERAL;
                  }
                }
                com_slime_ast_nodes_expressions_Literal.__qin_java_interfaces = ["com.slime.ast.AstNode"];

                const literal: any = new com_slime_ast_nodes_expressions_Literal();
                export const result = literal.type().name();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassGeneratedInterfaceReturnAliasSmoke",
                "generated-interface-return-alias");
        if (!"LITERAL".equals(result)) {
            throw new IllegalStateException("Expected generated enum alias result, got: " + result);
        }
        System.out.println("QinModuleClassGeneratedInterfaceReturnAliasSmokeTestMain OK");
    }
}
