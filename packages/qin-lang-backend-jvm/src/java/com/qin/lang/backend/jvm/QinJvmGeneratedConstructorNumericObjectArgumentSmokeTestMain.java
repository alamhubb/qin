package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a generated TypeScript constructor dispatcher can accept an Object-boxed
 * Java int and pass it to its typed number helper without a boxed Double cast.
 */
public final class QinJvmGeneratedConstructorNumericObjectArgumentSmokeTestMain {
    private QinJvmGeneratedConstructorNumericObjectArgumentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("qin.dynamicSemanticMode", "error");
        String source = """
                class GeneratedNumericBranch {
                  __qin_field_actionId: number | null = 0 as any
                  __qin_field_frontierId: number = 0 as any
                  __qin_field_providerId: number = 0 as any
                  __qin_field_branchTotal: number = 0 as any

                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length === 1 && typeof __qin_args[0] === "number") {
                      const actionId: any = __qin_args[0]
                      this.__qin_constructor_GeneratedNumericBranch_1_0(actionId)
                      return
                    }
                    if (__qin_args.length === 2 && typeof __qin_args[0] === "number" && typeof __qin_args[1] === "number") {
                      const frontierId: any = __qin_args[0]
                      const providerId: any = __qin_args[1]
                      this.__qin_constructor_GeneratedNumericBranch_2_1(frontierId, providerId)
                      return
                    }
                    if (__qin_args.length === 3 && typeof __qin_args[0] === "number" && typeof __qin_args[1] === "number") {
                      const frontierId: any = __qin_args[0]
                      const providerId: any = __qin_args[1]
                      const branchIndexes: any = __qin_args[2]
                      this.__qin_constructor_GeneratedNumericBranch_3_2(frontierId, providerId, branchIndexes)
                      return
                    }
                    throw new Error("Unsupported constructor")
                  }

                  __qin_constructor_GeneratedNumericBranch_1_0(actionId: number | null): void {
                    if (actionId < -1.0) {
                      throw new Error("bad action id")
                    }
                    this.__qin_field_actionId = actionId
                  }

                  __qin_constructor_GeneratedNumericBranch_2_1(frontierId: number, providerId: number): void {
                    if (frontierId < 0.0) {
                      throw new Error("bad frontier id")
                    }
                    if (providerId < -1.0) {
                      throw new Error("bad provider id")
                    }
                    this.__qin_field_frontierId = frontierId
                    this.__qin_field_providerId = providerId
                  }

                  __qin_constructor_GeneratedNumericBranch_3_2(frontierId: number, providerId: number, branchIndexes: __QinJavaUtilList<number | null>): void {
                    this.__qin_constructor_GeneratedNumericBranch_2_1(frontierId, providerId)
                    let total: number = 0.0
                    for (let index: number = 0.0; index < __qin_collection_size__(branchIndexes); index++) {
                      total = total + __qin_collection_get__(branchIndexes, index)
                    }
                    this.__qin_field_branchTotal = total
                  }

                  static create(actionId: any): any {
                    return new GeneratedNumericBranch(actionId)
                  }

                  static createPair(frontierId: any, providerId: any): any {
                    return new GeneratedNumericBranch(frontierId, providerId)
                  }

                  static createFromDataInput(): any {
                    let bytes: __QinJavaIoByteArrayOutputStream = new __QinJavaIoByteArrayOutputStream()
                    let output: __QinJavaIoDataOutputStream = new __QinJavaIoDataOutputStream(bytes)
                    output.writeInt(2.0)
                    output.writeInt(3.0)
                    output.writeInt(4.0)
                    output.writeInt(5.0)
                    output.close()
                    let input: __QinJavaIoDataInputStream = new __QinJavaIoDataInputStream(
                      new __QinJavaIoByteArrayInputStream(bytes.toByteArray()))
                    let frontierId: number = input.readInt()
                    let providerId: number = input.readInt()
                    let branchIndexes: __QinJavaUtilList<number | null> = new __QinJavaUtilArrayList()
                    branchIndexes.add(input.readInt())
                    branchIndexes.add(input.readInt())
                    return new GeneratedNumericBranch(frontierId, providerId, branchIndexes)
                  }

                  actionId(): number {
                    return this.__qin_field_actionId
                  }

                  total(): number {
                    return this.__qin_field_frontierId + this.__qin_field_providerId
                  }

                  branchTotal(): number {
                    return this.__qin_field_branchTotal
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmGeneratedConstructorNumericObjectArgumentSmokeTestMain.class.getClassLoader());
        Class<?> branchClass = loader.define("GeneratedNumericBranch", compiled.get("GeneratedNumericBranch"));
        Object branch = branchClass.getMethod("create", Object.class).invoke(null, Integer.valueOf(7));
        Object result = branchClass.getMethod("actionId").invoke(branch);
        if (!(result instanceof Double numericResult) || numericResult.doubleValue() != 7.0d) {
            throw new IllegalStateException("Expected numeric constructor helper to preserve 7.0, got " + result);
        }
        Object pair = branchClass.getMethod("createPair", Object.class, Object.class)
                .invoke(null, Integer.valueOf(2), Integer.valueOf(3));
        Object pairTotal = branchClass.getMethod("total").invoke(pair);
        if (!(pairTotal instanceof Double numericPairTotal) || numericPairTotal.doubleValue() != 5.0d) {
            throw new IllegalStateException("Expected pair constructor helper to preserve 5.0, got " + pairTotal);
        }
        Object dataInputPair = branchClass.getMethod("createFromDataInput").invoke(null);
        Object dataInputTotal = branchClass.getMethod("total").invoke(dataInputPair);
        Object branchTotal = branchClass.getMethod("branchTotal").invoke(dataInputPair);
        if (!(dataInputTotal instanceof Double numericDataInputTotal)
                || numericDataInputTotal.doubleValue() != 5.0d
                || !(branchTotal instanceof Double numericBranchTotal)
                || numericBranchTotal.doubleValue() != 9.0d) {
            throw new IllegalStateException(
                    "Expected DataInput numeric constructor helper to preserve 5.0/9.0, got "
                            + dataInputTotal
                            + "/"
                            + branchTotal);
        }

        System.out.println("QinJvmGeneratedConstructorNumericObjectArgumentSmokeTestMain OK");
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
