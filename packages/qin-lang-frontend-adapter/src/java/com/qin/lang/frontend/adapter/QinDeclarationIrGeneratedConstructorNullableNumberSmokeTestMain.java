package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;
import com.qin.lang.ir.QinIrTypeRef;

/**
 * Proves generated constructor helpers preserve nullable numeric parameters as
 * boxed numeric references so delegated null arguments are not unboxed.
 */
public final class QinDeclarationIrGeneratedConstructorNullableNumberSmokeTestMain {
    private QinDeclarationIrGeneratedConstructorNullableNumberSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class NullableNumberHolder {
                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length === 1 && typeof __qin_args[0] === "number") {
                      const maxSize: any = __qin_args[0]
                      this.__qin_constructor_NullableNumberHolder_1_0(maxSize)
                      return
                    }
                  }

                  __qin_constructor_NullableNumberHolder_1_0(maxSize: number): void {
                    this.__qin_constructor_NullableNumberHolder_2_1(maxSize, null)
                  }

                  __qin_constructor_NullableNumberHolder_2_1(maxSize: number, expireAfterMinutes: number | null): void {
                    if (maxSize <= 0.0) {
                      throw new Error("bad maxSize")
                    }
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration holder = program.classDeclarations().stream()
                .filter(classDeclaration -> "NullableNumberHolder".equals(classDeclaration.binaryName()))
                .findFirst()
                .orElseThrow();
        QinIrMethodDeclaration constructor = holder.methods().stream()
                .filter(method -> "__qin_constructor_NullableNumberHolder_2_1".equals(method.name()))
                .findFirst()
                .orElseThrow();
        QinIrTypeRef nullableNumberType = constructor.parameters().get(1).type();
        if (!"java.lang.Double".equals(nullableNumberType.binaryName())) {
            throw new IllegalStateException(
                    "Expected nullable generated numeric constructor parameter to be boxed Double, got "
                            + nullableNumberType);
        }

        System.out.println("QinDeclarationIrGeneratedConstructorNullableNumberSmokeTestMain OK");
    }
}
