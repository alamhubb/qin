package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrStringLiteral;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinFrontendLowererFileProbeMain {
    private QinFrontendLowererFileProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException("Usage: QinFrontendLowererFileProbeMain <source-file>");
        }
        Path file = Path.of(args[0]).toAbsolutePath().normalize();
        String source = Files.readString(file, StandardCharsets.UTF_8);
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            System.out.println("file=" + file);
            System.out.println("success=true");
            System.out.println("declarations=" + program.declarations().size());
            System.out.println("classes=" + program.classDeclarations().size());
            System.out.println("executionSteps=" + program.executionSteps().size());
            if (Boolean.getBoolean("qin.frontend.probe.classes")) {
                printClassModels(program);
            }
            if (Boolean.getBoolean("qin.frontend.probe.expressions")) {
                printExpressionStatements(program);
            }
            if (Boolean.getBoolean("qin.frontend.probe.functions")) {
                printFunctionModels(program);
            }
        } catch (Throwable e) {
            System.out.println("file=" + file);
            System.out.println("success=false");
            System.out.println("error=" + e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace(System.out);
            throw e;
        }
    }

    private static void printClassModels(QinIrProgram program) {
        for (QinIrClassDeclaration declaration : program.classDeclarations()) {
            System.out.println("class=" + declaration.binaryName()
                    + " fields=" + declaration.fields().size()
                    + " methods=" + declaration.methods().size()
                    + " interface=" + declaration.interfaceClass()
                    + " implements=" + declaration.implementsTypes());
            declaration.fields().forEach(field -> System.out.println("  field=" + field.name()
                    + " type=" + field.type()
                    + " static=" + field.staticField()
                    + " initializer=" + field.initializer()));
            for (QinIrMethodDeclaration method : declaration.methods()) {
                System.out.println("  method=" + method.name()
                        + " static=" + method.staticMethod()
                        + " params=" + method.parameters().size()
                        + " parameterTypes=" + parameterTypes(method)
                        + " abstract=" + method.abstractMethod()
                        + " body=" + method.bodyStatements());
            }
        }
    }

    private static void printExpressionStatements(QinIrProgram program) {
        for (int i = 0; i < program.expressionStatements().size(); i++) {
            System.out.println("expression[" + i + "]=" + program.expressionStatements().get(i).expression());
        }
    }

    private static void printFunctionModels(QinIrProgram program) {
        for (QinIrConstDeclaration declaration : program.declarations()) {
            System.out.println("declaration=" + declaration.name()
                    + " initializer=" + declaration.initializer().getClass().getSimpleName());
            QinIrObjectLiteral functionModel = asFunctionModel(declaration.initializer());
            if (functionModel == null && declaration.initializer() instanceof QinIrBuiltinCallExpression builtinCall) {
                System.out.println("  builtin=" + builtinCall.receiverName()
                        + "." + builtinCall.methodName()
                        + "/" + builtinCall.arguments().size());
                if (!builtinCall.arguments().isEmpty()) {
                    functionModel = asFunctionModel(builtinCall.arguments().get(0));
                }
            }
            if (functionModel == null) {
                continue;
            }
            QinIrObjectLiteral ast = objectProperty(functionModel, "ast");
            if (ast == null) {
                System.out.println("function=" + declaration.name() + " ast=externalized");
                continue;
            }
            QinIrArrayLiteral params = arrayProperty(ast, "params");
            int paramCount = params == null ? -1 : params.elements().size();
            System.out.println("function=" + declaration.name() + " params=" + paramCount);
            if (params != null) {
                for (int i = 0; i < params.elements().size(); i++) {
                    System.out.println("  param[" + i + "]=" + parameterName(params.elements().get(i)));
                }
            }
        }
    }

    private static QinIrObjectLiteral asFunctionModel(QinIrExpression expression) {
        if (!(expression instanceof QinIrObjectLiteral objectLiteral)) {
            return null;
        }
        QinIrExpression marker = property(objectLiteral, "__qin_function_model");
        if (marker instanceof QinIrStringLiteral stringLiteral && "slime-ast-v1".equals(stringLiteral.value())) {
            return objectLiteral;
        }
        return null;
    }

    private static QinIrObjectLiteral objectProperty(QinIrObjectLiteral objectLiteral, String key) {
        QinIrExpression value = property(objectLiteral, key);
        return value instanceof QinIrObjectLiteral nested ? nested : null;
    }

    private static QinIrArrayLiteral arrayProperty(QinIrObjectLiteral objectLiteral, String key) {
        QinIrExpression value = property(objectLiteral, key);
        return value instanceof QinIrArrayLiteral arrayLiteral ? arrayLiteral : null;
    }

    private static QinIrExpression property(QinIrObjectLiteral objectLiteral, String key) {
        for (QinIrObjectProperty property : objectLiteral.properties()) {
            if (key.equals(property.key())) {
                return property.value();
            }
        }
        return null;
    }

    private static String parameterName(QinIrExpression expression) {
        if (expression instanceof QinIrObjectLiteral objectLiteral) {
            QinIrObjectLiteral paramWrapper = objectProperty(objectLiteral, "param");
            if (paramWrapper != null) {
                return parameterName(paramWrapper);
            }
            QinIrExpression type = property(objectLiteral, "type");
            QinIrExpression name = property(objectLiteral, "name");
            if (type instanceof QinIrStringLiteral typeLiteral && name instanceof QinIrStringLiteral nameLiteral) {
                return typeLiteral.value() + ":" + nameLiteral.value();
            }
        }
        return expression.getClass().getSimpleName();
    }

    private static String parameterTypes(QinIrMethodDeclaration method) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < method.parameters().size(); i++) {
            if (i > 0) {
                result.append(", ");
            }
            var parameter = method.parameters().get(i);
            result.append(parameter.name()).append(":").append(parameter.type());
        }
        return result.append("]").toString();
    }
}
