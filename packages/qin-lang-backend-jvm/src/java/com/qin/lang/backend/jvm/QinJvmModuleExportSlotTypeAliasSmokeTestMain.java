package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a module export-slot alias such as SubhutiCst keeps the generated
 * declaration class type instead of lowering to an unresolved simple name.
 */
public final class QinJvmModuleExportSlotTypeAliasSmokeTestMain {
    private static final String SLOT = "__qesm_m29_e_com_subhuti_struct_SubhutiCst";
    private static final String GENERATED_CST = "com_subhuti_struct_SubhutiCst";

    private QinJvmModuleExportSlotTypeAliasSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                const __qesm_m29_e_com_subhuti_struct_SubhutiCst = __qin_global__("__qesm_m29_e_com_subhuti_struct_SubhutiCst");
                const SubhutiCst = __qin_export_get__(__qesm_m29_e_com_subhuti_struct_SubhutiCst);

                class com_subhuti_struct_SubhutiCst {
                }

                class CstAliasConsumer {
                  static identity(cst: SubhutiCst): any {
                    return cst
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source, Map.of(SLOT, GENERATED_CST));
        QinIrParameter parameter = findMethod(program, "CstAliasConsumer", "identity").parameters().get(0);
        if (!GENERATED_CST.equals(parameter.type().binaryName())) {
            throw new IllegalStateException(
                    "Expected SubhutiCst alias to lower to " + GENERATED_CST
                            + ", got " + parameter.type());
        }
        new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        System.out.println("QinJvmModuleExportSlotTypeAliasSmokeTestMain OK");
    }

    private static QinIrMethodDeclaration findMethod(
            QinIrProgram program,
            String className,
            String methodName) {
        for (QinIrClassDeclaration declaration : program.classDeclarations()) {
            if (!className.equals(declaration.simpleName())) {
                continue;
            }
            for (QinIrMethodDeclaration method : declaration.methods()) {
                if (methodName.equals(method.name())) {
                    return method;
                }
            }
        }
        throw new IllegalStateException("Missing method " + className + "." + methodName);
    }
}
