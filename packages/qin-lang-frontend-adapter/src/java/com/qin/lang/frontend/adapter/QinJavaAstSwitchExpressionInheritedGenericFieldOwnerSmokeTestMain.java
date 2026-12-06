package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStatementExpression;
import com.qin.lang.ir.QinIrSwitchExpression;

public final class QinJavaAstSwitchExpressionInheritedGenericFieldOwnerSmokeTestMain {
    private QinJavaAstSwitchExpressionInheritedGenericFieldOwnerSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                package com.example;

                class BaseConsumer {
                    void Greater() {}
                }

                class SlimeTokenConsumer extends BaseConsumer {
                    void Greater() {}
                }

                class Parser<T extends BaseConsumer> {
                    protected T tokenConsumer;

                    String tokenNameAt(int offset) {
                        return "";
                    }

                    boolean isParserFail() {
                        return false;
                    }
                }

                class ConcreteParser extends Parser<SlimeTokenConsumer> {
                    boolean consumeGreaterInTypeContextStatic() {
                        return switch (tokenNameAt(1)) {
                            case "Greater" -> {
                                tokenConsumer.Greater();
                                yield !isParserFail();
                            }
                            default -> false;
                        };
                    }
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration parser = program.classDeclarations().stream()
                .filter(candidate -> "ConcreteParser".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing ConcreteParser"));
        QinIrMethodDeclaration method = parser.methods().stream()
                .filter(candidate -> "consumeGreaterInTypeContextStatic".equals(candidate.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing switch expression method"));
        if (!(method.returnExpression() instanceof QinIrSwitchExpression switchExpression)
                || switchExpression.cases().isEmpty()
                || switchExpression.cases().get(0).consequent().size() < 2
                || !(switchExpression.cases().get(0).consequent().get(0) instanceof QinIrStatementExpression statementExpression)
                || !(statementExpression.expression() instanceof QinIrInstanceMethodCallExpression call)
                || !"com.example.SlimeTokenConsumer".equals(call.ownerBinaryName())
                || !(switchExpression.cases().get(0).consequent().get(1) instanceof com.qin.lang.ir.QinIrReturnStatement)) {
            throw new IllegalStateException(
                    "Expected switch block statement call to keep concrete inherited generic owner before yield, got "
                            + method.returnExpression());
        }

        System.out.println("QinJavaAstSwitchExpressionInheritedGenericFieldOwnerSmokeTestMain OK");
    }
}
