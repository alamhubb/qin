package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.util.Map;

/** Proves generated constructor delegation stays on statically owned helper calls. */
public final class QinJvmGeneratedConstructorDelegationStaticOwnerSmokeTestMain {
    private QinJvmGeneratedConstructorDelegationStaticOwnerSmokeTestMain() {
    }

    public static void main(String[] args) {
        System.setProperty("qin.dynamicSemanticMode", "error");
        String source = """
                class DelegatingCtorStaticOwner {
                  __qin_field_value: any = null as any;
                  constructor(value: any) {
                    this.__qin_constructor_DelegatingCtorStaticOwner_1_0(value);
                  }
                  __qin_constructor_DelegatingCtorStaticOwner_1_0(value: any): void {
                    ((...__qin_delegate_args) => {
                      if (__qin_delegate_args.length === 2) {
                        return this.__qin_constructor_DelegatingCtorStaticOwner_2_1(...__qin_delegate_args);
                      }
                      throw new Error("Unsupported constructor delegation");
                    })(value, null);
                  }
                  __qin_constructor_DelegatingCtorStaticOwner_2_1(value: any, fixedValue: any): void {
                    this.__qin_field_value = value;
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> classes = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        byte[] classBytes = classes.get("DelegatingCtorStaticOwner");
        if (classBytes == null) {
            throw new IllegalStateException("Missing DelegatingCtorStaticOwner class. Classes=" + classes.keySet());
        }
        ClassModel classModel = ClassFile.of().parse(classBytes);
        assertMethod(classModel, "__qin_constructor_DelegatingCtorStaticOwner_1_0");
        assertMethod(classModel, "__qin_constructor_DelegatingCtorStaticOwner_2_1");
        System.out.println("QinJvmGeneratedConstructorDelegationStaticOwnerSmokeTestMain OK");
    }

    private static void assertMethod(ClassModel classModel, String methodName) {
        boolean found = classModel.methods().stream()
                .anyMatch(method -> method.methodName().stringValue().equals(methodName));
        if (!found) {
            throw new IllegalStateException("Missing method " + methodName);
        }
    }
}
