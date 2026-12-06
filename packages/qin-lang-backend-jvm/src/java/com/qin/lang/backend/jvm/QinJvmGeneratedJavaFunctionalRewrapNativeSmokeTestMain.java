package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;
import java.util.Map;

/**
 * Proves generated overload wrappers can re-apply __qin_java_functional to an
 * already direct functional value without falling back to interpreted JS helper
 * calls.
 */
public final class QinJvmGeneratedJavaFunctionalRewrapNativeSmokeTestMain {
    private QinJvmGeneratedJavaFunctionalRewrapNativeSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedJavaFunctionalRewrapNativeProbe {
                  raw(): any {
                    return "ok"
                  }

                  executeRuleWrapper(...__qin_args: any[]): any {
                    if (__qin_args.length === 4
                        && (__qin_args[0] === null || __qin_args[0].__qinJavaFunctional === true)) {
                      return this.__qin_overload_executeRuleWrapper_4_1(
                        __qin_args[0],
                        __qin_args[1],
                        __qin_args[2],
                        __qin_args[3])
                    }
                    if (__qin_args.length === 5
                        && (__qin_args[0] === null || __qin_args[0].__qinJavaFunctional === true)) {
                      return __qin_args[0].get()
                    }
                    return "bad-arity"
                  }

                  __qin_overload_executeRuleWrapper_4_1(
                      targetFun: any,
                      ruleName: string,
                      className: string,
                      cacheKeyExtra: any): any {
                    const wrapped = __qin_java_functional(targetFun)
                    return this.executeRuleWrapper(wrapped, ruleName, className, cacheKeyExtra, true)
                  }

                  test(): any {
                    return this.executeRuleWrapper(__qin_java_functional(() => this.raw()), "R", "C", "")
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
        Class<?> defined = loader.loadClass("GeneratedJavaFunctionalRewrapNativeProbe");
        Object instance = defined.getDeclaredConstructor().newInstance();
        Object result = defined.getDeclaredMethod("test").invoke(instance);
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Unexpected generated functional rewrap result: " + result);
        }
        System.out.println("QinJvmGeneratedJavaFunctionalRewrapNativeSmokeTestMain passed.");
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
