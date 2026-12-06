package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/** Focused smoke for tagged structural Slime AST Map property lowering. */
public final class QinJvmStructuralSlimeAstPropertySmokeTestMain {
    private QinJvmStructuralSlimeAstPropertySmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                export class Owner {
                  process(body: Array<SlimeImportDeclaration>) {
                    for (const stmt of body) {
                      const importDecl: SlimeImportDeclaration = stmt as SlimeImportDeclaration;
                      const sourceLiteral: SlimeLiteral = importDecl.source;
                      const source: string = sourceLiteral.value as string;
                      return source;
                    }
                    return "";
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (classes.isEmpty()) {
            throw new IllegalStateException("Expected at least one generated class");
        }
        assertStructuralParameterLocFallbackCompiles();
        assertStructuralArrayIndexPropertyCompiles();
        assertSubhutiCstChildrenIndexCompiles();
        assertVariableDeclaratorInitMemberChainCompiles();
        assertSubhutiCstChildrenSecondIdentifierLoopCompiles();
        System.out.println("QinJvmStructuralSlimeAstPropertySmokeTestMain OK classes=" + classes.keySet());
    }

    private static void assertStructuralParameterLocFallbackCompiles() {
        String source = """
                export class Owner {
                  createImportSpecifier(imported: SlimeIdentifier, loc?: SubhutiSourceLocation) {
                    return {
                      type: "ImportSpecifier",
                      imported,
                      loc: loc || imported.loc
                    };
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (classes.isEmpty()) {
            throw new IllegalStateException("Expected structural parameter class output");
        }
    }

    private static void assertStructuralArrayIndexPropertyCompiles() {
        String source = """
                export class Owner {
                  firstImportType(body: Array<SlimeModuleDeclaration>) {
                    for (let i = 0; i < body.length; i++) {
                      return body[i].type;
                    }
                    return "";
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (classes.isEmpty()) {
            throw new IllegalStateException("Expected structural array-index class output");
        }
    }

    private static void assertSubhutiCstChildrenIndexCompiles() {
        String source = """
                export class Owner {
                  firstChildName(cst: SubhutiCst) {
                    const firstChild = cst.getChildren()[0];
                    return firstChild.getName();
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (classes.isEmpty()) {
            throw new IllegalStateException("Expected SubhutiCst children-index class output");
        }
    }

    private static void assertVariableDeclaratorInitMemberChainCompiles() {
        String source = """
                export class Owner {
                  cssMergeObjectName(result: SlimeVariableDeclarator) {
                    const initExpression: SlimeExpression = result.init as SlimeExpression;
                    if (initExpression && initExpression.type === "CallExpression") {
                      const callExpr: SlimeCallExpression = initExpression as SlimeCallExpression;
                      const calleeExpression: SlimeExpression = callExpr.callee as SlimeExpression;
                      if (calleeExpression && calleeExpression.type === "MemberExpression") {
                        const memberExpr: SlimeMemberExpression = calleeExpression as SlimeMemberExpression;
                        const objectIdentifier: SlimeIdentifier = memberExpr.object as SlimeIdentifier;
                        const propertyIdentifier: SlimeIdentifier = memberExpr.property as SlimeIdentifier;
                        if (objectIdentifier.name === "cssts" && propertyIdentifier.name === "merge") {
                          return objectIdentifier.name;
                        }
                      }
                    }
                    return "";
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (classes.isEmpty()) {
            throw new IllegalStateException("Expected VariableDeclarator init chain class output");
        }
    }

    private static void assertSubhutiCstChildrenSecondIdentifierLoopCompiles() {
        String source = """
                export class Owner {
                  secondIdentifierValue(cst: SubhutiCst) {
                    const children = cst.getChildren();
                    let identifierCount = 0;
                    let atomCst: SubhutiCst = cst;
                    for (const child of children) {
                      if (child.getName() === "IdentifierName") {
                        if (identifierCount === 1) atomCst = child;
                        identifierCount++;
                      }
                    }
                    if (identifierCount >= 2) {
                      return atomCst.getValue();
                    }
                    return "";
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        if (classes.isEmpty()) {
            throw new IllegalStateException("Expected SubhutiCst identifier-loop class output");
        }
    }
}
