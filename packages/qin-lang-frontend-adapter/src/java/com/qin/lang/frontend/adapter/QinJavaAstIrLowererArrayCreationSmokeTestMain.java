package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrArrayCreationExpression;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeKind;

public final class QinJavaAstIrLowererArrayCreationSmokeTestMain {
    private QinJavaAstIrLowererArrayCreationSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                package com.example;
                class Holder {
                    Object[] refs = new Object[2];
                    int[] counts = new int[3];
                    String[][] names = new String[1][];
                }
                """;

        QinIrProgram program = new QinJavaAstIrLowerer().lowerSource(source);
        QinIrClassDeclaration holder = program.classDeclarations().get(0);

        QinIrArrayCreationExpression refs = arrayCreation(field(holder, "refs"));
        require(refs.componentType().kind() == QinIrTypeKind.CLASS, "Object[] component type kind");
        require("java.lang.Object".equals(refs.componentType().binaryName()), "Object[] component owner");
        require(refs.dimensions().size() == 1, "Object[] dimension count");
        require(number(refs.dimensions().get(0)) == 2.0, "Object[] length");
        require(refs.trailingEmptyDimensions() == 0, "Object[] trailing dimensions");

        QinIrArrayCreationExpression counts = arrayCreation(field(holder, "counts"));
        require(counts.componentType().kind() == QinIrTypeKind.INT, "int[] component type kind");
        require(counts.dimensions().size() == 1, "int[] dimension count");
        require(number(counts.dimensions().get(0)) == 3.0, "int[] length");
        require(counts.trailingEmptyDimensions() == 0, "int[] trailing dimensions");

        QinIrArrayCreationExpression names = arrayCreation(field(holder, "names"));
        require(names.componentType().kind() == QinIrTypeKind.STRING, "String[][] component type kind");
        require(names.dimensions().size() == 1, "String[][] sized dimension count");
        require(number(names.dimensions().get(0)) == 1.0, "String[][] outer length");
        require(names.trailingEmptyDimensions() == 1, "String[][] trailing empty dimension");

        System.out.println("QinJavaAstIrLowererArrayCreationSmokeTestMain OK");
    }

    private static QinIrFieldDeclaration field(QinIrClassDeclaration owner, String name) {
        return owner.fields().stream()
                .filter(field -> name.equals(field.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing field " + name));
    }

    private static QinIrArrayCreationExpression arrayCreation(QinIrFieldDeclaration field) {
        require(field.initializer() instanceof QinIrArrayCreationExpression,
                field.name() + " initializer lowers to array creation");
        return (QinIrArrayCreationExpression) field.initializer();
    }

    private static double number(Object expression) {
        require(expression instanceof QinIrNumberLiteral, "dimension is numeric");
        return ((QinIrNumberLiteral) expression).value();
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
