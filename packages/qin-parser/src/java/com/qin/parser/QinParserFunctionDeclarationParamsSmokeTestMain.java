package com.qin.parser;

import com.slime.ast.AstNode;
import com.slime.ast.Pattern;
import com.slime.ast.nodes.declarations.FunctionDeclaration;
import com.slime.ast.nodes.expressions.Identifier;
import com.slime.ast.nodes.misc.Program;
import com.slime.ast.nodes.modules.ExportNamedDeclaration;
import com.subhuti.debug.TreeFormatHelper;
import com.subhuti.struct.SubhutiCst;

import java.util.List;

/**
 * Focused smoke for preserving formal parameters on exported JS functions.
 */
public final class QinParserFunctionDeclarationParamsSmokeTestMain {
    private QinParserFunctionDeclarationParamsSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                export function __qin_init_enum_value(value, name, ordinal) {
                  value.__qinEnumName = name;
                }
                """;

        QinParserFacade facade = new QinParserFacade();
        SubhutiCst cst = facade.createProgramCst(source);
        Program program = facade.createProgramAst(cst);
        FunctionDeclaration function = firstFunctionDeclaration(program);

        if (function == null) {
            throw new IllegalStateException("Expected exported FunctionDeclaration");
        }

        List<Pattern> params = function.params();
        if (params.size() != 3) {
            SubhutiCst functionCst = findFirstByName(cst, "FunctionDeclaration");
            System.out.println("FunctionDeclaration CST:");
            System.out.println(TreeFormatHelper.formatCstWithLocation(functionCst));
            throw new IllegalStateException("Expected 3 function params, got " + params.size());
        }

        requireParam(params, 0, "value");
        requireParam(params, 1, "name");
        requireParam(params, 2, "ordinal");

        if (function.parameterMetadata() == null || function.parameterMetadata().size() != 3) {
            throw new IllegalStateException("Expected 3 function parameter metadata entries");
        }

        System.out.println("QinParserFunctionDeclarationParamsSmokeTestMain OK");
    }

    private static FunctionDeclaration firstFunctionDeclaration(Program program) {
        if (program == null || program.body() == null) {
            return null;
        }
        for (AstNode node : program.body()) {
            if (node instanceof FunctionDeclaration functionDeclaration) {
                return functionDeclaration;
            }
            if (node instanceof ExportNamedDeclaration exportNamed
                    && exportNamed.declaration() instanceof FunctionDeclaration functionDeclaration) {
                return functionDeclaration;
            }
        }
        return null;
    }

    private static void requireParam(List<Pattern> params, int index, String expectedName) {
        Pattern param = params.get(index);
        if (!(param instanceof Identifier identifier) || !expectedName.equals(identifier.name())) {
            throw new IllegalStateException(
                    "Expected param[" + index + "]=" + expectedName + ", got " + param);
        }
    }

    private static SubhutiCst findFirstByName(SubhutiCst cst, String name) {
        if (cst == null) {
            return null;
        }
        if (name.equals(cst.getName())) {
            return cst;
        }
        List<SubhutiCst> children = cst.getChildren();
        if (children == null) {
            return null;
        }
        for (SubhutiCst child : children) {
            SubhutiCst found = findFirstByName(child, name);
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
