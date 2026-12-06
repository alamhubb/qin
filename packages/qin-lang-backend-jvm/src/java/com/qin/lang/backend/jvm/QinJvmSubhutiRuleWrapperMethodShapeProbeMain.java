package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;

public final class QinJvmSubhutiRuleWrapperMethodShapeProbeMain {
    private QinJvmSubhutiRuleWrapperMethodShapeProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { Subhuti, SubhutiRule } from "subhuti"

                class RuleWrapperBase {
                  __qin_field_depth: number = 0

                  executeRuleWrapper(...args: any[]): any {
                    const targetFun = args[0]
                    const ruleName = args[1]
                    const topLevel = this.__qin_field_depth === 0
                    if (topLevel && ruleName === "InheritedRule") {
                      return "nested rule became top-level"
                    }
                    this.__qin_field_depth = this.__qin_field_depth + 1
                    const result = targetFun.get()
                    this.__qin_field_depth = this.__qin_field_depth - 1
                    return result
                  }

                  InheritedRule(): any {
                    return this.executeRuleWrapper(() => {
                      return "ok"
                    }, "InheritedRule", "RuleWrapperBase", "")
                  }
                }

                @Subhuti
                class RuleWrapperParser extends RuleWrapperBase {
                  @SubhutiRule
                  Program(): any {
                    return this.Statement()
                  }

                  @SubhutiRule
                  Statement(): any {
                    return this.InheritedRule()
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        dump(loader.loadClass("RuleWrapperBase"));
        dump(loader.loadClass("RuleWrapperParser"));
    }

    private static void dump(Class<?> type) {
        System.out.println(type.getName());
        Method[] methods = type.getDeclaredMethods();
        Arrays.stream(methods)
                .sorted(Comparator.comparing(Method::getName).thenComparingInt(Method::getParameterCount))
                .forEach(method -> System.out.println(
                        "  " + method.getName() + Arrays.toString(method.getParameterTypes())
                                + " -> " + method.getReturnType().getTypeName()));
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        private ByteArrayClassLoader(Map<String, byte[]> classes) {
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String binaryName) throws ClassNotFoundException {
            byte[] bytes = classes.get(binaryName);
            if (bytes == null) {
                return super.findClass(binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
