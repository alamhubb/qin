package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves a typed local keeps its declared receiver type after assignment from
 * an Object/any-returning expression.
 */
public final class QinJvmParsedTypedLocalObjectAssignmentMemberAccessSmokeTestMain {
    private QinJvmParsedTypedLocalObjectAssignmentMemberAccessSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class com_subhuti_parser_SubhutiLookaheadPlan$Llk$Node {
                  __qin_field_count: number = 1
                }

                class com_subhuti_parser_SubhutiLookaheadPlan$Llk$Transition {
                  __qin_field_anyValue: com_subhuti_parser_SubhutiLookaheadPlan$Llk$Node = null
                }

                class com_subhuti_parser_SubhutiLookaheadPlan$Llk$Box {
                  __qin_field_value: any = null

                  get(key: number): any {
                    return this.__qin_field_value
                  }
                }

                class Probe {
                  static read(box: com_subhuti_parser_SubhutiLookaheadPlan$Llk$Box): number {
                    let transition: com_subhuti_parser_SubhutiLookaheadPlan$Llk$Transition = null
                    transition = box.get(0)
                    if (transition.__qin_field_anyValue == null) {
                      transition.__qin_field_anyValue = new com_subhuti_parser_SubhutiLookaheadPlan$Llk$Node()
                    }
                    return transition.__qin_field_anyValue.__qin_field_count
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> nodeClass = loader.define(
                "com_subhuti_parser_SubhutiLookaheadPlan$Llk$Node",
                compiled.get("com_subhuti_parser_SubhutiLookaheadPlan$Llk$Node"));
        Class<?> transitionClass = loader.define(
                "com_subhuti_parser_SubhutiLookaheadPlan$Llk$Transition",
                compiled.get("com_subhuti_parser_SubhutiLookaheadPlan$Llk$Transition"));
        Class<?> boxClass = loader.define(
                "com_subhuti_parser_SubhutiLookaheadPlan$Llk$Box",
                compiled.get("com_subhuti_parser_SubhutiLookaheadPlan$Llk$Box"));
        Class<?> probeClass = loader.define("Probe", compiled.get("Probe"));

        Object transition = transitionClass.getDeclaredConstructor().newInstance();
        Object box = boxClass.getDeclaredConstructor().newInstance();
        boxClass.getMethod("set__qin_field_value", Object.class).invoke(box, transition);
        Object result = probeClass.getMethod("read", boxClass).invoke(null, box);
        if (!(result instanceof Number number) || number.doubleValue() != 1.0d) {
            throw new IllegalStateException("Expected typed local member read to return 1.0, got: " + result);
        }
        Object anyValue = transitionClass.getMethod("get__qin_field_anyValue").invoke(transition);
        if (anyValue == null || !nodeClass.isInstance(anyValue)) {
            throw new IllegalStateException("Expected typed local assignment to initialize anyValue, got: " + anyValue);
        }

        System.out.println("QinJvmParsedTypedLocalObjectAssignmentMemberAccessSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null || bytes.length == 0) {
                throw new IllegalStateException("Missing class bytes for " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
