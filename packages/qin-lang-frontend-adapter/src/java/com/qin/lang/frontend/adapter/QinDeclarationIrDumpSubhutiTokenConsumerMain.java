package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;
import com.slime.ast.nodes.misc.Program;
import com.subhuti.struct.SubhutiCst;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Temporary diagnostic main for the generated SubhutiTokenConsumer lowering path.
 */
public final class QinDeclarationIrDumpSubhutiTokenConsumerMain {
    private QinDeclarationIrDumpSubhutiTokenConsumerMain() {
    }

    public static void main(String[] args) throws Exception {
        Path path = args.length == 0
                ? Path.of("D:/project/qkyproject/qinall/qin/packages/qin-language/generated/qin-parser-ts/com/subhuti/lookahead/SubhutiTokenConsumer.ts")
                : Path.of(args[0]);
        String source = Files.readString(path);
        QinParsedSource parsed = new QinParserFacade().parseSource(source);
        Program astProgram = parsed.requireProgram();
        System.out.println("imports java=" + parsed.javaImports().size() + " js=" + parsed.jsImports().size());
        SubhutiCst cst = parsed.cst();
        System.out.println("cst importDeclaration=" + countByName(cst, "ImportDeclaration"));
        System.out.println("cst moduleItem=" + countByName(cst, "ModuleItem"));
        System.out.println("cst statementListItem=" + countByName(cst, "StatementListItem"));
        System.out.println("cst importToken=" + countByName(cst, "Import"));
        printRootChildren(cst);
        printModuleBodyChildren(cst);
        printFirstNamedImports(cst);
        printFirstStatementListItem(cst);
        for (Object statement : astProgram.body()) {
            System.out.println("stmt=" + statement.getClass().getSimpleName());
        }
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        for (QinIrClassDeclaration declaration : program.classDeclarations()) {
            System.out.println("class=" + declaration.binaryName());
            for (QinIrMethodDeclaration method : declaration.methods()) {
                System.out.println("  method=" + method.name() + "/" + method.parameters().size());
            }
        }
    }

    private static int countByName(SubhutiCst cst, String name) {
        if (cst == null) {
            return 0;
        }
        int count = name.equals(cst.getName()) ? 1 : 0;
        if (cst.getChildren() == null) {
            return count;
        }
        for (SubhutiCst child : cst.getChildren()) {
            count += countByName(child, name);
        }
        return count;
    }

    private static void printFirstStatementListItem(SubhutiCst cst) {
        if (cst == null) {
            return;
        }
        if ("StatementListItem".equals(cst.getName())) {
            System.out.println("firstStatementListItem=" + cst.getName() + ":" + cst.getValue());
            if (cst.getChildren() != null) {
                for (SubhutiCst child : cst.getChildren()) {
                    System.out.println("  child=" + child.getName() + ":" + child.getValue());
                    if (child.getChildren() != null) {
                        for (SubhutiCst grandChild : child.getChildren()) {
                            System.out.println("    grandChild=" + grandChild.getName() + ":" + grandChild.getValue());
                        }
                    }
                }
            }
            return;
        }
        if (cst.getChildren() != null) {
            for (SubhutiCst child : cst.getChildren()) {
                printFirstStatementListItem(child);
                break;
            }
        }
    }

    private static void printRootChildren(SubhutiCst cst) {
        if (cst == null) {
            return;
        }
        System.out.println("root=" + cst.getName() + ":" + cst.getValue());
        if (cst.getChildren() == null) {
            return;
        }
        for (SubhutiCst child : cst.getChildren()) {
            System.out.println("rootChild=" + child.getName() + ":" + child.getValue());
        }
    }

    private static void printModuleBodyChildren(SubhutiCst cst) {
        if (cst == null || cst.getChildren() == null) {
            return;
        }
        for (SubhutiCst child : cst.getChildren()) {
            if (!"ModuleBody".equals(child.getName())) {
                continue;
            }
            System.out.println("moduleBody=" + child.getName() + ":" + child.getValue());
            if (child.getChildren() == null) {
                return;
            }
            for (SubhutiCst moduleChild : child.getChildren()) {
                System.out.println("  moduleChild=" + moduleChild.getName() + ":" + moduleChild.getValue());
            }
            return;
        }
    }

    private static void printFirstNamedImports(SubhutiCst cst) {
        SubhutiCst namedImports = findFirstByName(cst, "NamedImports");
        if (namedImports == null) {
            return;
        }
        System.out.println("namedImports=" + namedImports.getName() + ":" + namedImports.getValue());
        if (namedImports.getChildren() == null) {
            return;
        }
        for (SubhutiCst child : namedImports.getChildren()) {
            System.out.println("  namedImportChild=" + child.getName() + ":" + child.getValue());
            if (child.getChildren() != null) {
                for (SubhutiCst grandChild : child.getChildren()) {
                    System.out.println("    namedImportGrandChild=" + grandChild.getName() + ":" + grandChild.getValue());
                }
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
