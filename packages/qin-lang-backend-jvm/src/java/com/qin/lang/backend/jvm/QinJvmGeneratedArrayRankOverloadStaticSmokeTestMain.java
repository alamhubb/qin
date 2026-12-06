package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves generated overload dispatch keeps TS array element/rank facts static.
 */
public final class QinJvmGeneratedArrayRankOverloadStaticSmokeTestMain {
    private QinJvmGeneratedArrayRankOverloadStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedArrayRankOverloadProbe {
                  names: string[] = null as any
                  keys: string[][] = null as any

                  pick(...__qin_args: any[]): string {
                    throw new Error("dispatcher must be resolved statically")
                  }

                  __qin_overload_pick_2_0(names: string[], count: number): string {
                    return "names"
                  }

                  __qin_overload_pick_2_1(keys: string[][], count: number): string {
                    return "keys"
                  }

                  runNames(): string {
                    return this.pick(this.names, 1)
                  }

                  runKeys(): string {
                    return this.pick(this.keys, 1)
                  }
                }
                """;
        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define(
                "GeneratedArrayRankOverloadProbe",
                compiled.get("GeneratedArrayRankOverloadProbe"));
        Object probe = probeClass.getDeclaredConstructor().newInstance();
        Object names = probeClass.getMethod("runNames").invoke(probe);
        Object keys = probeClass.getMethod("runKeys").invoke(probe);
        if (!"names".equals(names)) {
            throw new IllegalStateException("Expected string[] overload, got " + names);
        }
        if (!"keys".equals(keys)) {
            throw new IllegalStateException("Expected string[][] overload, got " + keys);
        }

        System.out.println("QinJvmGeneratedArrayRankOverloadStaticSmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        Class<?> define(String name, byte[] bytecode) {
            return defineClass(name, bytecode, 0, bytecode.length);
        }
    }
}
