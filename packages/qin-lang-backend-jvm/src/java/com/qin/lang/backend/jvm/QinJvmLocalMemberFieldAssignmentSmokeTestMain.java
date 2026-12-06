package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves local typed member field assignment uses the static field/property path.
 */
public final class QinJvmLocalMemberFieldAssignmentSmokeTestMain {
    private QinJvmLocalMemberFieldAssignmentSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class Stats {
                  totalNodes: number = 0
                }

                class Probe {
                  bump(stats: Stats): number {
                    stats.totalNodes = stats.totalNodes + 1
                    stats.totalNodes++
                    return stats.totalNodes
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);

        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> statsClass = loader.define("Stats", compiled.get("Stats"));
        Class<?> probeClass = loader.define("Probe", compiled.get("Probe"));
        Object stats = statsClass.getDeclaredConstructor().newInstance();
        Object probe = probeClass.getDeclaredConstructor().newInstance();

        Object result = probeClass.getMethod("bump", statsClass).invoke(probe, stats);
        if (!(result instanceof Number number) || number.doubleValue() != 2.0d) {
            throw new IllegalStateException("Expected bump(stats) to return 2.0, got: " + result);
        }
        Object stored = statsClass.getMethod("getTotalNodes").invoke(stats);
        if (!(stored instanceof Number storedNumber) || storedNumber.doubleValue() != 2.0d) {
            throw new IllegalStateException("Expected stats.totalNodes to be 2.0, got: " + stored);
        }

        System.out.println("QinJvmLocalMemberFieldAssignmentSmokeTestMain OK");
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
