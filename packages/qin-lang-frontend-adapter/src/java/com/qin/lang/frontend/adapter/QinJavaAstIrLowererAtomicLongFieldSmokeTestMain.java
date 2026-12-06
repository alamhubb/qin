package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeKind;

public final class QinJavaAstIrLowererAtomicLongFieldSmokeTestMain {
    private QinJavaAstIrLowererAtomicLongFieldSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                package com.example;
                import java.util.concurrent.atomic.AtomicLong;
                class Holder {
                    private static final AtomicLong NEXT_GRAMMAR_ID = new AtomicLong();
                    private final long grammarId = NEXT_GRAMMAR_ID.incrementAndGet();
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration holder = program.classDeclarations().get(0);
        QinIrFieldDeclaration counter = holder.fields().stream()
                .filter(field -> "NEXT_GRAMMAR_ID".equals(field.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing NEXT_GRAMMAR_ID field"));

        require(counter.staticField(), "AtomicLong field remains static");
        require(counter.type().kind() == QinIrTypeKind.CLASS, "AtomicLong field remains class typed");
        require("java.util.concurrent.atomic.AtomicLong".equals(counter.type().binaryName()),
                "AtomicLong field binary name, got " + counter.type());
        require(counter.initializer() instanceof QinIrJavaNewExpression,
                "AtomicLong initializer lowers to Java new expression");
        QinIrJavaNewExpression initializer = (QinIrJavaNewExpression) counter.initializer();
        require("java.util.concurrent.atomic.AtomicLong".equals(initializer.ownerBinaryName()),
                "AtomicLong initializer owner");

        System.out.println("QinJavaAstIrLowererAtomicLongFieldSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
