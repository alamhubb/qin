package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStatementExpression;

public final class QinJavaAstInheritedGenericFieldOwnerSmokeTestMain {
    private QinJavaAstInheritedGenericFieldOwnerSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                package com.example;

                class BaseConsumer {
                    void Dot() {}
                }

                class SlimeTokenConsumer extends BaseConsumer {
                    void Dot() {}
                }

                class Parser<T extends BaseConsumer> {
                    protected T tokenConsumer;
                }

                class ConcreteParser extends Parser<SlimeTokenConsumer> {
                    void runBare() {
                        tokenConsumer.Dot();
                    }

                    void runThis() {
                        this.tokenConsumer.Dot();
                    }
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration parser = program.classDeclarations().stream()
                .filter(candidate -> "ConcreteParser".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing ConcreteParser"));

        requireOwner(parser, "runBare");
        requireOwner(parser, "runThis");

        System.out.println("QinJavaAstInheritedGenericFieldOwnerSmokeTestMain OK");
    }

    private static void requireOwner(QinIrClassDeclaration parser, String methodName) {
        QinIrMethodDeclaration method = parser.methods().stream()
                .filter(candidate -> methodName.equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing method " + methodName));
        if (method.bodyStatements().size() != 1
                || !(method.bodyStatements().get(0) instanceof QinIrStatementExpression statementExpression)
                || !(statementExpression.expression() instanceof QinIrInstanceMethodCallExpression call)
                || !"com.example.SlimeTokenConsumer".equals(call.ownerBinaryName())) {
            throw new IllegalStateException(
                    "Expected concrete inherited generic field owner for " + methodName
                            + ", got " + method.bodyStatements());
        }
    }
}
