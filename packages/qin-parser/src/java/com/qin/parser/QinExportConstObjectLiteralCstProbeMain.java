package com.qin.parser;

import com.slime.ast.AstNode;
import com.slime.ast.nodes.declarations.VariableDeclaration;
import com.slime.ast.nodes.misc.Program;
import com.slime.ast.nodes.modules.ExportNamedDeclaration;
import com.subhuti.debug.TreeFormatHelper;
import com.subhuti.struct.SubhutiCst;

/**
 * Focused diagnostic for {@code export const x = { ... }} CST-to-AST lowering.
 */
public final class QinExportConstObjectLiteralCstProbeMain {
    private QinExportConstObjectLiteralCstProbeMain() {
    }

    public static void main(String[] args) {
        String source = """
                export const qinJavaSdkCompatibility = {
                  target: "java8-web-subset",
                  supported: {
                    "java.lang.String": "partial"
                  },
                  unsupported: ["JNI"]
                };
                """;
        QinParserFacade facade = new QinParserFacade();
        SubhutiCst cst = facade.createProgramCst(source);
        SubhutiCst initializer = findFirstByName(cst, "Initializer");
        System.out.println("Initializer CST:");
        System.out.println(TreeFormatHelper.formatCstWithLocation(initializer));

        Program program = facade.createProgramAst(cst);
        System.out.println("Program body size: " + program.body().size());
        for (AstNode statement : program.body()) {
            System.out.println("Statement: " + statement.getClass().getSimpleName());
            if (statement instanceof ExportNamedDeclaration exportNamedDeclaration
                    && exportNamedDeclaration.declaration() instanceof VariableDeclaration variableDeclaration
                    && !variableDeclaration.declarations().isEmpty()
                    && variableDeclaration.declarations().get(0).init() != null) {
                System.out.println("Initializer AST: "
                        + variableDeclaration.declarations().get(0).init().getClass().getSimpleName()
                        + " "
                        + variableDeclaration.declarations().get(0).init());
            }
        }
    }

    private static SubhutiCst findFirstByName(SubhutiCst cst, String name) {
        if (cst == null) {
            return null;
        }
        if (name.equals(cst.getName())) {
            return cst;
        }
        if (cst.getChildren() == null) {
            return null;
        }
        for (SubhutiCst child : cst.getChildren()) {
            SubhutiCst found = findFirstByName(child, name);
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
