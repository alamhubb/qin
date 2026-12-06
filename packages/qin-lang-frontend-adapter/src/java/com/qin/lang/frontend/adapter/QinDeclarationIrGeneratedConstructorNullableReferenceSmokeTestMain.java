package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

/**
 * Proves generated constructor delegation with a null reference argument keeps
 * the typed target parameter instead of widening it to Object.
 */
public final class QinDeclarationIrGeneratedConstructorNullableReferenceSmokeTestMain {
    private QinDeclarationIrGeneratedConstructorNullableReferenceSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class Coverage {
                  ruleCount(): number {
                    return 1
                  }
                }

                class Metadata {
                  coverage(): Coverage {
                    return null as any
                  }
                }

                class Holder {
                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length === 0) {
                      ((...__qin_delegate_args) => {
                        return this.__qin_constructor_Holder_1_0(...__qin_delegate_args)
                      })(null)
                      return
                    }
                    if (__qin_args.length === 1) {
                      const metadata: any = __qin_args[0]
                      this.__qin_constructor_Holder_1_0(metadata)
                      return
                    }
                  }

                  __qin_constructor_Holder_1_0(metadata: Metadata): void {
                    let count: number = metadata == null ? 0 : metadata.coverage().ruleCount()
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration holder = program.classDeclarations().stream()
                .filter(classDeclaration -> "Holder".equals(classDeclaration.binaryName()))
                .findFirst()
                .orElseThrow();
        QinIrMethodDeclaration constructor = holder.methods().stream()
                .filter(method -> "__qin_constructor_Holder_1_0".equals(method.name()))
                .findFirst()
                .orElseThrow();
        QinIrTypeRef metadataType = constructor.parameters().get(0).type();
        require("Metadata".equals(metadataType.binaryName()),
                "nullable generated constructor reference parameter should stay Metadata, got " + metadataType);

        System.out.println("QinDeclarationIrGeneratedConstructorNullableReferenceSmokeTestMain OK");
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new IllegalStateException("Expected " + label);
        }
    }
}
