package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrConstDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;

import java.util.Map;

/**
 * Proves an imported binding with module-export class-slot evidence lowers static
 * class calls to Qin's fixed static method IR instead of runtime method calls.
 */
public final class QinDeclarationIrNamedImportStaticClassCallSmokeTestMain {
    private QinDeclarationIrNamedImportStaticClassCallSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                const com_subhuti_struct_SubhutiCreateToken = __qin_export_get__(__qesm_token_factory)

                const token = com_subhuti_struct_SubhutiCreateToken.createRegToken("Name", "[a-z]+")
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(
                source,
                Map.of("__qesm_token_factory", "com_subhuti_struct_SubhutiCreateToken"));
        QinIrConstDeclaration tokenDeclaration = null;
        for (QinIrConstDeclaration declaration : program.declarations()) {
            if ("token".equals(declaration.name())) {
                tokenDeclaration = declaration;
                break;
            }
        }
        if (tokenDeclaration == null) {
            throw new IllegalStateException("Expected token declaration to be lowered");
        }
        if (!(tokenDeclaration.initializer() instanceof QinIrStaticMethodCallExpression staticCall)) {
            throw new IllegalStateException("Expected named imported class call to lower to static method IR, got: "
                    + tokenDeclaration.initializer().getClass().getSimpleName()
                    + " declarations="
                    + program.declarations());
        }
        if (!"com_subhuti_struct_SubhutiCreateToken".equals(staticCall.ownerBinaryName())) {
            throw new IllegalStateException("Unexpected static owner: " + staticCall.ownerBinaryName());
        }
        if (!"createRegToken".equals(staticCall.methodName())) {
            throw new IllegalStateException("Unexpected static method: " + staticCall.methodName());
        }
        if (staticCall.arguments().size() != 2) {
            throw new IllegalStateException("Unexpected static argument count: " + staticCall.arguments().size());
        }

        System.out.println("QinDeclarationIrNamedImportStaticClassCallSmokeTestMain OK");
    }
}
