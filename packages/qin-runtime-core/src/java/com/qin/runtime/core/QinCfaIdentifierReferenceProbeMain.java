package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinCfaIrStage;
import com.qin.lang.pipeline.cfa.QinCfaIrStageResult;
import com.qin.lang.pipeline.cfa.QinCfaSemanticStage;
import com.qin.lang.pipeline.cfa.QinCfaSemanticStageResult;
import com.qin.lang.pipeline.cfa.ir.QinCfaProgram;
import com.qin.lang.module.resolver.QinLinkedModuleSection;
import com.qin.lang.module.resolver.QinLinkedModuleSource;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class QinCfaIdentifierReferenceProbeMain {
    private QinCfaIdentifierReferenceProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            throw new IllegalArgumentException(
                    "Usage: QinCfaIdentifierReferenceProbeMain <project-root> <entry-file> <identifier-name>");
        }
        Path projectRoot = Path.of(args[0]).toAbsolutePath().normalize();
        Path entryFile = Path.of(args[1]).toAbsolutePath().normalize();
        String targetName = args[2];

        QinCfaSemanticStageResult semantic = new QinCfaSemanticStage()
                .executeForModuleClasses(entryFile, projectRoot);
        QinLinkedModuleSource linkedSource = semantic.linkedSource();
        System.out.println("modules=" + linkedSource.moduleSections().size());
        for (QinLinkedModuleSection section : linkedSource.moduleSections()) {
            QinCfaSemanticStageResult sectionSemantic = new QinCfaSemanticStageResult(
                    new QinLinkedModuleSource(
                            linkedSource.entryFile(),
                            section.classSource(),
                            "",
                            linkedSource.modules(),
                            List.of(),
                            linkedSource.imports(),
                            linkedSource.moduleGraph()),
                    semantic.semanticModel());
            QinCfaIrStageResult ir = new QinCfaIrStage().execute(sectionSemantic, Map.of());
            System.out.println("moduleIndex=" + section.index()
                    + " file=" + section.file()
                    + " declarations=" + ir.cfaProgram().declarations().size()
                    + " expressions=" + ir.cfaProgram().expressionStatements().size()
                    + " steps=" + ir.cfaProgram().executionSteps().size());
            Finder finder = new Finder(targetName);
            finder.scanProgram(ir.cfaProgram());
            System.out.println("matches=" + finder.matches);
        }
    }

    private static final class Finder {
        private final String targetName;
        private int matches;

        private Finder(String targetName) {
            this.targetName = targetName;
        }

        private void scanProgram(QinCfaProgram program) {
            for (int i = 0; i < program.declarations().size(); i++) {
                scanExpression(program.declarations().get(i).initializer(),
                        "decl#" + i + "(" + program.declarations().get(i).name() + ")");
            }
            for (int i = 0; i < program.expressionStatements().size(); i++) {
                scanExpression(program.expressionStatements().get(i).expression(), "expr#" + i);
            }
            for (int i = 0; i < program.consoleValueLogs().size(); i++) {
                scanExpression(program.consoleValueLogs().get(i).value(), "consoleValue#" + i);
            }
        }

        private void scanExpression(QinCfaProgram.Expression expression, String path) {
            if (expression instanceof QinCfaProgram.IdentifierReference identifierReference) {
                if (targetName.equals(identifierReference.name())) {
                    matches++;
                    System.out.println("MATCH " + path + " -> Identifier(" + identifierReference.name() + ")");
                }
                return;
            }
            if (expression instanceof QinCfaProgram.BuiltinCallExpression call) {
                for (int i = 0; i < call.arguments().size(); i++) {
                    scanExpression(call.arguments().get(i),
                            path + " -> Builtin(" + call.receiverName() + "." + call.methodName()
                                    + ").arg" + i);
                }
                return;
            }
            if (expression instanceof QinCfaProgram.FunctionLiteral functionLiteral) {
                scanExpression(functionLiteral.returnExpression(), path + " -> Function.return");
                return;
            }
            if (expression instanceof QinCfaProgram.LetExpression letExpression) {
                for (int i = 0; i < letExpression.localDeclarations().size(); i++) {
                    scanExpression(letExpression.localDeclarations().get(i).initializer(),
                            path + " -> Let.local#" + i
                                    + "(" + letExpression.localDeclarations().get(i).name() + ")");
                }
                for (int i = 0; i < letExpression.leadingExpressions().size(); i++) {
                    scanExpression(letExpression.leadingExpressions().get(i),
                            path + " -> Let.leading#" + i);
                }
                scanExpression(letExpression.resultExpression(), path + " -> Let.result");
                return;
            }
            if (expression instanceof QinCfaProgram.ObjectLiteral objectLiteral) {
                for (int i = 0; i < objectLiteral.properties().size(); i++) {
                    scanExpression(objectLiteral.properties().get(i).value(),
                            path + " -> Object." + objectLiteral.properties().get(i).key() + "#" + i);
                }
                return;
            }
            if (expression instanceof QinCfaProgram.ArrayLiteral arrayLiteral) {
                for (int i = 0; i < arrayLiteral.elements().size(); i++) {
                    scanExpression(arrayLiteral.elements().get(i), path + " -> Array#" + i);
                }
                return;
            }
            if (expression instanceof QinCfaProgram.SequenceExpression sequenceExpression) {
                for (int i = 0; i < sequenceExpression.leadingExpressions().size(); i++) {
                    scanExpression(sequenceExpression.leadingExpressions().get(i),
                            path + " -> Sequence.leading#" + i);
                }
                scanExpression(sequenceExpression.resultExpression(), path + " -> Sequence.result");
            }
        }
    }
}
