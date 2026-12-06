package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrLetExpression;
import com.qin.lang.ir.QinIrLocalDeclarationExpression;
import com.qin.lang.ir.QinIrLocalDeclarationStatement;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStatement;
import com.qin.lang.ir.QinIrTypeRef;

/**
 * Proves Java var locals initialized from typed collection get calls keep their
 * concrete element type in IR instead of becoming Object/any downstream.
 */
public final class QinJavaAstIrLowererVarCollectionGetTypeSmokeTestMain {
    private QinJavaAstIrLowererVarCollectionGetTypeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                package probe;
                import java.util.ArrayDeque;
                import java.util.List;

                class Edge {
                }

                class Node {
                    private List<Edge> edges;

                    List<Edge> callEdges() {
                        return edges;
                    }
                }

                class Probe {
                    List<Edge> run(List<Node> nodes, int index) {
                        nodes.size();
                        var node = nodes.get(index);
                        return node.callEdges();
                    }

                    Node pop(ArrayDeque<Node> pending) {
                        pending.size();
                        var node = pending.removeFirst();
                        return node;
                    }
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration probe = program.classDeclarations().stream()
                .filter(classDeclaration -> "probe.Probe".equals(classDeclaration.binaryName()))
                .findFirst()
                .orElseThrow();
        QinIrMethodDeclaration run = probe.methods().stream()
                .filter(method -> "run".equals(method.name()))
                .findFirst()
                .orElseThrow();
        if (!run.bodyStatements().isEmpty()) {
            QinIrStatement secondStatement = run.bodyStatements().get(1);
            require(secondStatement instanceof QinIrLocalDeclarationStatement,
                    "second run statement should be local declaration");
            QinIrLocalDeclarationStatement node = (QinIrLocalDeclarationStatement) secondStatement;
            require("node".equals(node.name()), "local declaration statement name");
            requireNodeType(node.declaredType(), "node var collection get statement type");
        } else if (run.returnExpression() instanceof QinIrLetExpression letExpression) {
            require(letExpression.leadingExpressions().get(0) instanceof QinIrLocalDeclarationExpression,
                    "first run expression should be local declaration expression");
            QinIrLocalDeclarationExpression node =
                    (QinIrLocalDeclarationExpression) letExpression.leadingExpressions().get(0);
            require("node".equals(node.name()), "local declaration expression name");
            requireNodeType(node.declaredType(), "node var collection get expression type");
        } else {
            throw new IllegalStateException("Expected run method to preserve a local declaration");
        }
        QinIrMethodDeclaration pop = probe.methods().stream()
                .filter(method -> "pop".equals(method.name()))
                .findFirst()
                .orElseThrow();
        QinIrStatement secondPopStatement = pop.bodyStatements().get(1);
        require(secondPopStatement instanceof QinIrLocalDeclarationStatement,
                "second pop statement should be local declaration");
        QinIrLocalDeclarationStatement dequeNode = (QinIrLocalDeclarationStatement) secondPopStatement;
        require("node".equals(dequeNode.name()), "deque local declaration statement name");
        requireNodeType(dequeNode.declaredType(), "node var deque removeFirst type");

        System.out.println("QinJavaAstIrLowererVarCollectionGetTypeSmokeTestMain OK");
    }

    private static void requireNodeType(QinIrTypeRef type, String label) {
        require(type != null, label + " should exist");
        require("probe.Node".equals(type.binaryName()), label + ": " + type);
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
