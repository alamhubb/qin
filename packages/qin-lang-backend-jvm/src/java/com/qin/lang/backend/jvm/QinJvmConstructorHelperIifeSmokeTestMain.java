package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.util.Map;

/** Proves generated constructor helper methods with static IIFE bodies stay in the JVM declaration surface. */
public final class QinJvmConstructorHelperIifeSmokeTestMain {
    private QinJvmConstructorHelperIifeSmokeTestMain() {
    }

    public static void main(String[] args) {
        String source = """
                class DelegatingCtor {
                  __qin_field_value: any = null as any;
                  constructor(value: any) {
                    this.__qin_constructor_DelegatingCtor_1_0(value);
                  }
                  __qin_constructor_DelegatingCtor_1_0(value: any): void {
                    ((...__qin_delegate_args) => {
                      if (__qin_delegate_args.length === 2) {
                        return this.__qin_constructor_DelegatingCtor_2_1(...__qin_delegate_args);
                      }
                      throw new Error("Unsupported constructor delegation");
                    })(value, null);
                  }
                  __qin_constructor_DelegatingCtor_2_1(value: any, fixedValue: any): void {
                    (() => {
                      this.__qin_field_value = value;
                      return null;
                    })();
                  }
                }
                class StaticExpressionIife {
                  getChildCount(children: any): any {
                    return ((value) => value === null ? 0 : (Array.isArray(value) ? value.length : value.size()))(children);
                  }
                  writeComputedReceiver(entry: any, depth: any, value: any): any {
                    entry.getValue()[depth] = value;
                    return entry.getValue()[depth];
                  }
                  bitwiseOrAssign(flag: any): any {
                    let changed: any = false;
                    changed |= flag;
                    return changed;
                  }
                  reassignParameter(prefixAnalysis: any): any {
                    if (prefixAnalysis === null) {
                      prefixAnalysis = this.getChildCount(null);
                    }
                    return prefixAnalysis;
                  }
                  returnWithFinally(marker: any): any {
                    try {
                      return "value";
                    } finally {
                      marker.add("finally");
                    }
                  }
                  typedArrayLength(values: StaticExpressionIife[]): any {
                    return values.length;
                  }
                  updateParameter(targetCount: number): any {
                    targetCount++;
                    return targetCount;
                  }
                  localEarlyReturn(input: any): any {
                    let body: any = this.getChildCount(null);
                    if (body === input) {
                      return body;
                    }
                    return body;
                  }
                  elementUpdateCounter(nextIndex: number[]): any {
                    return nextIndex[0]++;
                  }
                  toString(): any {
                    return this.getChildCount(null);
                  }
                }
                class GeneratedReason {
                  static __qin_field_A: any = __qin_init_enum_value(new GeneratedReason(), "A", 0);
                  static __qin_field_B: any = __qin_init_enum_value(new GeneratedReason(), "B", 1);
                  constructor() {}
                }
                class GeneratedEnumMetadataUse {
                  select(left: GeneratedReason, right: GeneratedReason): any {
                    return left.ordinal() >= right.ordinal() ? left.name() : right.toString();
                  }
                }
                class EnclosingStatic {
                  static selection(value: any): any {
                    return value;
                  }
                }
                class EnclosingStatic$Nested {
                  select(value: any): any {
                    return this.selection(value);
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        byte[] classBytes = classes.get("DelegatingCtor");
        if (classBytes == null) {
            throw new IllegalStateException("Missing DelegatingCtor class. Classes=" + classes.keySet());
        }
        ClassModel classModel = ClassFile.of().parse(classBytes);
        boolean hasHelper = classModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue()
                        .equals("__qin_constructor_DelegatingCtor_1_0"));
        if (!hasHelper) {
            throw new IllegalStateException("Missing generated constructor helper method in classfile");
        }
        boolean hasDelegateTarget = classModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue()
                        .equals("__qin_constructor_DelegatingCtor_2_1"));
        if (!hasDelegateTarget) {
            throw new IllegalStateException("Missing generated constructor delegate target method in classfile");
        }
        byte[] expressionIifeBytes = classes.get("StaticExpressionIife");
        if (expressionIifeBytes == null) {
            throw new IllegalStateException("Missing StaticExpressionIife class. Classes=" + classes.keySet());
        }
        ClassModel expressionIifeClassModel = ClassFile.of().parse(expressionIifeBytes);
        boolean hasExpressionIifeMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("getChildCount"));
        if (!hasExpressionIifeMethod) {
            throw new IllegalStateException("Missing static expression IIFE-backed method in classfile");
        }
        boolean hasComputedReceiverWriteMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("writeComputedReceiver"));
        if (!hasComputedReceiverWriteMethod) {
            throw new IllegalStateException("Missing computed receiver assignment method in classfile");
        }
        boolean hasCompoundAssignmentMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("bitwiseOrAssign"));
        if (!hasCompoundAssignmentMethod) {
            throw new IllegalStateException("Missing compound assignment method in classfile");
        }
        boolean hasParameterReassignmentMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("reassignParameter"));
        if (!hasParameterReassignmentMethod) {
            throw new IllegalStateException("Missing parameter reassignment method in classfile");
        }
        boolean hasReturnWithFinallyMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("returnWithFinally"));
        if (!hasReturnWithFinallyMethod) {
            throw new IllegalStateException("Missing return-with-finally method in classfile");
        }
        boolean hasTypedArrayLengthMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("typedArrayLength"));
        if (!hasTypedArrayLengthMethod) {
            throw new IllegalStateException("Missing typed array length method in classfile");
        }
        boolean hasUpdateParameterMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("updateParameter"));
        if (!hasUpdateParameterMethod) {
            throw new IllegalStateException("Missing parameter update method in classfile");
        }
        boolean hasLocalEarlyReturnMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("localEarlyReturn"));
        if (!hasLocalEarlyReturnMethod) {
            throw new IllegalStateException("Missing local early-return method in classfile");
        }
        boolean hasElementUpdateMethod = expressionIifeClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("elementUpdateCounter"));
        if (!hasElementUpdateMethod) {
            throw new IllegalStateException("Missing element update method in classfile");
        }
        new ByteArrayClassLoader().define("StaticExpressionIife", expressionIifeBytes);
        byte[] enumMetadataBytes = classes.get("GeneratedEnumMetadataUse");
        if (enumMetadataBytes == null) {
            throw new IllegalStateException("Missing GeneratedEnumMetadataUse class. Classes=" + classes.keySet());
        }
        ClassModel enumMetadataClassModel = ClassFile.of().parse(enumMetadataBytes);
        boolean hasEnumMetadataMethod = enumMetadataClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("select"));
        if (!hasEnumMetadataMethod) {
            throw new IllegalStateException("Missing generated enum metadata method in classfile");
        }
        byte[] nestedStaticBytes = classes.get("EnclosingStatic$Nested");
        if (nestedStaticBytes == null) {
            throw new IllegalStateException("Missing EnclosingStatic$Nested class. Classes=" + classes.keySet());
        }
        ClassModel nestedStaticClassModel = ClassFile.of().parse(nestedStaticBytes);
        boolean hasNestedSelectionMethod = nestedStaticClassModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals("select"));
        if (!hasNestedSelectionMethod) {
            throw new IllegalStateException("Missing nested enclosing static selection method in classfile");
        }
        System.out.println("QinJvmConstructorHelperIifeSmokeTestMain passed bytes=" + classBytes.length);
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
