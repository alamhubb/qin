package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrInstanceMethodCallExpression;
import com.qin.lang.ir.QinIrJavaNewExpression;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;
import com.slime.ast.nodes.declarations.VariableDeclaration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Proves a statically known Java/Qin instance receiver may be used as an
 * initializer expression without falling back to dynamic call lowering.
 */
public final class QinRuntimeJavaInstanceCallInitializerSmokeTestMain {
    private QinRuntimeJavaInstanceCallInitializerSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                const cst = parser.Program();
                """;

        QinParsedSource parsed = new QinParserFacade().parseSource(source);
        VariableDeclaration declaration = (VariableDeclaration) parsed.requireProgram().body().get(0);
        Map<String, com.qin.lang.ir.QinIrExpression> declarationLookup = new HashMap<>();
        declarationLookup.put("parser", new QinIrJavaNewExpression(
                "com.example.ParserProbe",
                "com.example.ParserProbe",
                List.of()));
        QinIrConstDeclaration cst = new QinLegacySlimeIrLowerer()
                .lowerVariableDeclaration(declaration, Map.of(), declarationLookup)
                .get(0);
        if (!(cst.initializer() instanceof QinIrInstanceMethodCallExpression call)
                || !(call.receiver() instanceof QinIrIdentifierReference receiver)
                || !"parser".equals(receiver.name())
                || !"Program".equals(call.methodName())
                || !"com.example.ParserProbe".equals(call.ownerBinaryName())) {
            throw new IllegalStateException("Expected static Java instance initializer call, got "
                    + cst.initializer());
        }

        System.out.println("QinRuntimeJavaInstanceCallInitializerSmokeTestMain OK");
    }
}
