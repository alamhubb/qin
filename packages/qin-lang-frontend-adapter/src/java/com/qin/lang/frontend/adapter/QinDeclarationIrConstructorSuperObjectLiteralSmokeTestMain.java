package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrIdentifierReference;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a TypeScript-style constructor keeps its source-visible parameter list
 * while lowering an explicit super(..., objectLiteral) call as super arguments.
 * This is the generated OvsParser(sourceCode = '') -> CssTsParser(sourceCode,
 * { tokenConsumer, tokenDefinitions }) shape.
 */
public final class QinDeclarationIrConstructorSuperObjectLiteralSmokeTestMain {
    private QinDeclarationIrConstructorSuperObjectLiteralSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class CssTsParser {
                  constructor(sourceCode: string, options: any) {
                  }
                }

                class OvsTokenConsumer {
                }

                const ovs6Tokens = []

                class OvsParser extends CssTsParser {
                  constructor(sourceCode: string = '') {
                    super(sourceCode, { tokenConsumer: OvsTokenConsumer, tokenDefinitions: ovs6Tokens })
                  }
                }
                """;

        requireConstructorShape(new QinFrontendLowerer().lowerSource(source));

        String importedSource = """
                const CssTsParser = __qin_export_get__(__qesm_m1_e_CssTsParser)
                const OvsTokenConsumer = __qin_export_get__(__qesm_m2_e_OvsTokenConsumer)
                const ovs6Tokens = __qin_export_get__(__qesm_m2_e_ovs6Tokens)
                const SubhutiClass = __qin_export_get__(__qesm_m3_e_Subhuti)

                @SubhutiClass
                export default class OvsParser extends CssTsParser<OvsTokenConsumer> {
                  constructor(sourceCode: string = '') {
                    super(sourceCode, { tokenConsumer: OvsTokenConsumer, tokenDefinitions: ovs6Tokens })
                  }
                }
                """;

        requireConstructorShape(new QinFrontendLowerer().lowerSource(
                importedSource,
                Map.of(
                        "__qesm_m1_e_CssTsParser", "CssTsParser",
                        "__qesm_m2_e_OvsTokenConsumer", "OvsTokenConsumer",
                        "__qesm_m2_e_ovs6Tokens", "ovs6Tokens",
                        "__qesm_m3_e_Subhuti", "Subhuti")));

        System.out.println("QinDeclarationIrConstructorSuperObjectLiteralSmokeTestMain OK");
    }

    private static void requireConstructorShape(QinIrProgram program) {
        QinIrClassDeclaration parserDeclaration = null;
        for (QinIrClassDeclaration declaration : program.classDeclarations()) {
            if ("OvsParser".equals(declaration.simpleName())) {
                parserDeclaration = declaration;
                break;
            }
        }
        if (parserDeclaration == null) {
            throw new IllegalStateException("Expected OvsParser declaration");
        }
        QinIrMethodDeclaration constructor = null;
        for (QinIrMethodDeclaration method : parserDeclaration.methods()) {
            if ("constructor".equals(method.name())) {
                constructor = method;
                break;
            }
        }
        if (constructor == null) {
            throw new IllegalStateException("Expected OvsParser constructor");
        }
        if (constructor.parameters().size() != 1
                || !"sourceCode".equals(constructor.parameters().get(0).name())) {
            throw new IllegalStateException("Constructor parameters should preserve source API, got "
                    + constructor.parameters());
        }
        if (constructor.superArguments().size() != 2) {
            throw new IllegalStateException("Expected two explicit super arguments, got "
                    + constructor.superArguments());
        }
        if (!(constructor.superArguments().get(0) instanceof QinIrIdentifierReference first)
                || !"sourceCode".equals(first.name())) {
            throw new IllegalStateException("Expected first super argument to be sourceCode, got "
                    + constructor.superArguments().get(0));
        }
        if (!(constructor.superArguments().get(1) instanceof QinIrObjectLiteral objectLiteral)
                || !hasProperty(objectLiteral, "tokenConsumer")
                || !hasProperty(objectLiteral, "tokenDefinitions")) {
            throw new IllegalStateException("Expected second super argument to be token options object, got "
                    + constructor.superArguments().get(1));
        }

    }

    private static boolean hasProperty(QinIrObjectLiteral objectLiteral, String key) {
        for (QinIrObjectProperty property : objectLiteral.properties()) {
            if (key.equals(property.key())) {
                return true;
            }
        }
        return false;
    }
}
