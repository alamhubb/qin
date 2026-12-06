package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrMemberAccessExpression;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;

public final class QinJavaAstIrLowererStaticFieldReceiverSmokeTestMain {
    private QinJavaAstIrLowererStaticFieldReceiverSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                package com.example;
                class Mode {
                    static Mode DEFAULT_MODE = new Mode();
                    boolean same(Mode other) {
                        return Mode.DEFAULT_MODE.equals(other);
                    }
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration mode = program.classDeclarations().get(0);
        QinIrMethodDeclaration same = mode.methods().stream()
                .filter(method -> "same".equals(method.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing same method"));

        require(!(same.returnExpression() instanceof QinIrStaticMethodCallExpression),
                "static field receiver must not lower to static method call");
        require(same.returnExpression() instanceof QinIrInstanceMethodCallExpression,
                "static field receiver lowers to instance method call");
        QinIrInstanceMethodCallExpression call = (QinIrInstanceMethodCallExpression) same.returnExpression();
        require("equals".equals(call.methodName()), "method call name");
        require(call.receiver() instanceof QinIrMemberAccessExpression,
                "receiver keeps class static field access, got " + call.receiver().getClass().getName());
        QinIrMemberAccessExpression receiver = (QinIrMemberAccessExpression) call.receiver();
        require("com.example.Mode".equals(receiver.objectName()), "static field owner");
        require("DEFAULT_MODE".equals(receiver.propertyName()), "static field name");
        System.out.println("QinJavaAstIrLowererStaticFieldReceiverSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
