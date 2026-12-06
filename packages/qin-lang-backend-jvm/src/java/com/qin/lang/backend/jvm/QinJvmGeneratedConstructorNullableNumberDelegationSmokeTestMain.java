package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrMethodDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated constructor helper delegation can pass null to a nullable
 * boxed numeric parameter without unboxing it through Number.doubleValue().
 */
public final class QinJvmGeneratedConstructorNullableNumberDelegationSmokeTestMain {
    private QinJvmGeneratedConstructorNullableNumberDelegationSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("qin.dynamicSemanticMode", "error");
        String source = """
                class NullableNumberHolder {
                  __qin_field_seen: number = 0 as any

                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length === 1 && typeof __qin_args[0] === "number") {
                      const maxSize: any = __qin_args[0]
                      this.__qin_constructor_NullableNumberHolder_1_0(maxSize)
                      return
                    }
                    throw new Error("Unsupported constructor")
                  }

                  __qin_constructor_NullableNumberHolder_1_0(maxSize: number): void {
                    this.__qin_constructor_NullableNumberHolder_2_1(maxSize, null)
                  }

                  __qin_constructor_NullableNumberHolder_2_1(maxSize: number, expireAfterMinutes: number | null): void {
                    if (maxSize <= 0.0) {
                      throw new Error("bad maxSize")
                    }
                    this.__qin_field_seen = expireAfterMinutes == null ? maxSize : expireAfterMinutes
                  }

                  static create(maxSize: any): any {
                    return new NullableNumberHolder(maxSize)
                  }

                  seen(): number {
                    return this.__qin_field_seen
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration declaration = program.classDeclarations().stream()
                .filter(candidate -> "NullableNumberHolder".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow();
        QinIrMethodDeclaration helper = declaration.methods().stream()
                .filter(candidate -> "__qin_constructor_NullableNumberHolder_2_1".equals(candidate.name()))
                .findFirst()
                .orElseThrow();
        if (!"java.lang.Double".equals(helper.parameters().get(1).type().binaryName())) {
            throw new IllegalStateException(
                    "Expected nullable helper parameter to be boxed Double, got "
                            + helper.parameters().get(1).type());
        }
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmGeneratedConstructorNullableNumberDelegationSmokeTestMain.class.getClassLoader());
        Class<?> holderClass = loader.define("NullableNumberHolder", compiled.get("NullableNumberHolder"));
        Object holder = holderClass.getMethod("create", Object.class).invoke(null, Double.valueOf(7.0d));
        Object seen = holderClass.getMethod("seen").invoke(holder);
        if (!(seen instanceof Double numericSeen) || numericSeen.doubleValue() != 7.0d) {
            throw new IllegalStateException("Expected nullable constructor delegation to preserve 7.0, got " + seen);
        }

        System.out.println("QinJvmGeneratedConstructorNullableNumberDelegationSmokeTestMain OK");
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
