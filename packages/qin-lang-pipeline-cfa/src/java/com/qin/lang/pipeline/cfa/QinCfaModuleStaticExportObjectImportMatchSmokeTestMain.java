package com.qin.lang.pipeline.cfa;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrReturnStatement;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrStringLiteral;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves module-class lowering preserves static object-literal export facts
 * across import aliases before declaration-class method dispatch.
 */
public final class QinCfaModuleStaticExportObjectImportMatchSmokeTestMain {
    private QinCfaModuleStaticExportObjectImportMatchSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        String previousSequential = System.getProperty("qin.moduleClass.sequential");
        System.setProperty("qin.dynamicSemanticMode", "error");
        System.setProperty("qin.moduleClass.sequential", "true");
        try {
            Path root = Files.createTempDirectory("qin-static-export-object-import-");
            Path tokenTypes = root.resolve("token-types.ts");
            Path base = root.resolve("base.ts");
            Path parser = root.resolve("parser.ts");

            Files.writeString(tokenTypes, """
                    export const SlimeTokenType = {
                      RBrace: "RBrace",
                    } as const
                    """, StandardCharsets.UTF_8);
            Files.writeString(base, """
                    export class SubhutiTokenLookahead {
                      match(tokenName: string): boolean {
                        return tokenName === "RBrace"
                      }
                    }
                    """, StandardCharsets.UTF_8);
            Files.writeString(parser, """
                    import { SubhutiTokenLookahead } from './base.ts'
                    import { SlimeTokenType } from './token-types.ts'

                    export default class OvsParser extends SubhutiTokenLookahead {
                      isRenderBodyDone(): boolean {
                        return this.match(SlimeTokenType.RBrace)
                      }
                    }
                    """, StandardCharsets.UTF_8);

            QinCfaModuleClassCompileResult result = new QinSlimeCfaCompiler().compileModuleClasses(
                    QinCfaCompileRequest.forJvm(parser, root, "StaticExportObjectImportProbe"));
            QinCfaModuleClassFile parserModule = result.moduleClasses().stream()
                    .filter(moduleClass -> moduleClass.sourceFile().equals(parser.toAbsolutePath().normalize()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing parser module class"));
            requireStaticStringMatchArgument(parserModule);
            System.out.println("QinCfaModuleStaticExportObjectImportMatchSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
            if (previousSequential == null) {
                System.clearProperty("qin.moduleClass.sequential");
            } else {
                System.setProperty("qin.moduleClass.sequential", previousSequential);
            }
        }
    }

    private static void requireStaticStringMatchArgument(QinCfaModuleClassFile parserModule) {
        QinIrClassDeclaration parser = parserModule.irBeforeLowering().classDeclarations().stream()
                .filter(candidate -> "OvsParser".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing OvsParser declaration"));
        QinIrMethodDeclaration method = parser.methods().stream()
                .filter(candidate -> "isRenderBodyDone".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing isRenderBodyDone method"));
        QinIrExpression returned = returnedExpression(method);
        if (!(returned instanceof QinIrInstanceMethodCallExpression call)
                || !"match".equals(call.methodName())
                || call.arguments().size() != 1
                || !(call.arguments().get(0) instanceof QinIrStringLiteral literal)
                || !"RBrace".equals(literal.value())) {
            throw new IllegalStateException("Expected this.match(\"RBrace\") after static export-slot propagation, got: "
                    + returned);
        }
    }

    private static QinIrExpression returnedExpression(QinIrMethodDeclaration method) {
        if (method.returnExpression() != null) {
            return method.returnExpression();
        }
        for (QinIrStatement statement : method.bodyStatements()) {
            if (statement instanceof QinIrReturnStatement returnStatement) {
                return returnStatement.value();
            }
        }
        throw new IllegalStateException("Expected returned expression in lowered method: " + method);
    }
}
