package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;
import java.util.Map;

/**
 * Proves Qin-owned @SubhutiRule decorators lower to JVM rule wrappers.
 */
public final class QinJvmSubhutiRuleWrapperSmokeTestMain {
    private QinJvmSubhutiRuleWrapperSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import { Subhuti, SubhutiRule } from "subhuti"

                class RuleWrapperBase {
                  __qin_field_topRuleName: string = ""
                  __qin_field_topClassName: string = ""
                  __qin_field_topCacheKeyExtra: any = null

                  executeRuleWrapper(...args: any[]): any {
                    const ruleName: string = args[1]
                    const className: string = args[2]
                    const cacheKeyExtra = args[3]
                    this.__qin_field_topRuleName = ruleName
                    this.__qin_field_topClassName = className
                    this.__qin_field_topCacheKeyExtra = cacheKeyExtra
                    return "ok"
                  }

                }

                @Subhuti
                class RuleWrapperParser extends RuleWrapperBase {
                  executeRuleWrapper(...args: any[]): any {
                    return super.executeRuleWrapper(...args)
                  }

                  @SubhutiRule
                  Program(): any {
                    return "raw-program"
                  }

                  @SubhutiRule
                  Statement(): any {
                    return "raw-statement"
                  }

                  topRuleName(): any {
                    return this.__qin_field_topRuleName
                  }

                  topClassName(): any {
                    return this.__qin_field_topClassName
                  }

                  topCacheKeyExtra(): any {
                    return this.__qin_field_topCacheKeyExtra
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        program.classDeclarations().stream()
                .filter(candidate -> "RuleWrapperParser".equals(candidate.simpleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing RuleWrapperParser"))
                .methods()
                .forEach(method -> {
                    if (("Program".equals(method.name()) || "Statement".equals(method.name()))
                            && method.annotations().stream().noneMatch(annotation ->
                            "com.subhuti.parser.SubhutiRule".equals(annotation.ownerBinaryName()))) {
                        throw new IllegalStateException("Missing SubhutiRule annotation on " + method.name()
                                + ": " + method.annotations());
                    }
                });
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> defined = loader.loadClass("RuleWrapperParser");
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("Program").invoke(instance);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected nested rule depth to be preserved, got: " + result);
        }
        Object topRuleName = defined.getDeclaredMethod("topRuleName").invoke(instance);
        if (!"Program".equals(topRuleName)) {
            throw new IllegalStateException("Expected top-level Subhuti rule name Program, got: " + topRuleName);
        }
        Object topClassName = defined.getDeclaredMethod("topClassName").invoke(instance);
        if (!"RuleWrapperParser".equals(topClassName)) {
            throw new IllegalStateException("Expected top-level Subhuti class name RuleWrapperParser, got: " + topClassName);
        }
        Object topCacheKeyExtra = defined.getDeclaredMethod("topCacheKeyExtra").invoke(instance);
        if (topCacheKeyExtra == null) {
            throw new IllegalStateException("Expected non-null top-level Subhuti cache key extra");
        }
        defined.getDeclaredMethod("__qin_subhuti_raw_Program");
        defined.getDeclaredMethod("__qin_subhuti_raw_Statement");
        System.out.println("QinJvmSubhutiRuleWrapperSmokeTestMain passed.");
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
