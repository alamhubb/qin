package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Array;
import java.util.Map;

/**
 * Proves a statically typed local derived from a nested string array element
 * keeps array length and element access static for JVM .class emission.
 */
public final class QinJvmParsedNestedStringArrayLocalLengthSmokeTestMain {
    private QinJvmParsedNestedStringArrayLocalLengthSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class Probe {
                  static firstLength(currentTokenKeys: any[]): number {
                    if (currentTokenKeys.length == 0) {
                      return 0
                    }
                    let firstTokenKeys: string[] = currentTokenKeys[0]
                    if (firstTokenKeys == null || firstTokenKeys.length == 0) {
                      return 0
                    }
                    let total: number = 0
                    for (let index: number = 0; index < firstTokenKeys.length; index++) {
                      let tokenKey: string = firstTokenKeys[index]
                      if (tokenKey != null && !tokenKey.isBlank()) {
                        total = total + 1
                      }
                    }
                    return total
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define("Probe", compiled.get("Probe"));
        Object outer = Array.newInstance(String[].class, 1);
        Array.set(outer, 0, new String[]{"if", "", null, "while"});
        Object result = probeClass.getMethod("firstLength", Object[].class).invoke(null, outer);
        if (!(result instanceof Number number) || number.doubleValue() != 2.0d) {
            throw new IllegalStateException("Expected nested string array nonblank count 2.0, got: " + result);
        }

        assertTypedAnyArrayLocalLength();
        System.out.println("QinJvmParsedNestedStringArrayLocalLengthSmokeTestMain OK");
    }

    private static void assertTypedAnyArrayLocalLength() throws Exception {
        String source = """
                class TypedAnyArrayLocalProbe {
                  createFormalParametersAst(value: any): any {
                    return value
                  }

                  count(value: any): number {
                    const rawParams: any[] = this.createFormalParametersAst(value)
                    let total: number = 0
                    for (let index: number = 0; index < rawParams.length; index++) {
                      if (rawParams[index] != null) {
                        total = total + 1
                      }
                    }
                    return total
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define("TypedAnyArrayLocalProbe", compiled.get("TypedAnyArrayLocalProbe"));
        Object instance = probeClass.getDeclaredConstructor().newInstance();
        Object result = probeClass.getMethod("count", Object.class)
                .invoke(instance, (Object) new Object[]{"first", null, "third"});
        if (!(result instanceof Number number) || number.doubleValue() != 2.0d) {
            throw new IllegalStateException("Expected typed any[] local non-null count 2.0, got: " + result);
        }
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
