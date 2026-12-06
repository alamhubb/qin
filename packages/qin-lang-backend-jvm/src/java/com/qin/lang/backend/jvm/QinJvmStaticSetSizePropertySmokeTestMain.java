package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrFieldDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves TypeScript Set<T> fields and their fixed size property stay on the
 * static Qin-owned JavaEsmSetObject path.
 */
public final class QinJvmStaticSetSizePropertySmokeTestMain {
    private QinJvmStaticSetSizePropertySmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class StaticSetSizeProbe {
                  usedAtoms: Set<string> = new Set()

                  hasAtoms(): boolean {
                    return this.usedAtoms.size > 0
                  }

                  addAtom(name: string): boolean {
                    this.usedAtoms.add(name)
                    return this.usedAtoms.has(name)
                  }

                  clearAtoms(): boolean {
                    this.usedAtoms.clear()
                    return this.usedAtoms.size == 0
                  }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        QinIrClassDeclaration probe = program.classDeclarations().stream()
                .filter(candidate -> "StaticSetSizeProbe".equals(candidate.binaryName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing StaticSetSizeProbe declaration"));
        QinIrFieldDeclaration usedAtoms = probe.fields().stream()
                .filter(field -> "usedAtoms".equals(field.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing usedAtoms field"));
        if (!"com.qin.lang.runtime.JavaEsmSetObject".equals(usedAtoms.type().binaryName())) {
            throw new IllegalStateException(
                    "Expected usedAtoms to lower to JavaEsmSetObject, got: " + usedAtoms.type());
        }

        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        ByteArrayClassLoader loader = new ByteArrayClassLoader();
        Class<?> probeClass = loader.define("StaticSetSizeProbe", compiled.get("StaticSetSizeProbe"));
        Object instance = probeClass.getDeclaredConstructor().newInstance();
        Object result = probeClass.getDeclaredMethod("hasAtoms").invoke(instance);
        if (!Boolean.FALSE.equals(result)) {
            throw new IllegalStateException("Expected empty Set.size to be false, got: " + result);
        }
        Object addResult = probeClass.getDeclaredMethod("addAtom", String.class).invoke(instance, "atom-a");
        if (!Boolean.TRUE.equals(addResult)) {
            throw new IllegalStateException("Expected Set.add/has to stay statically callable, got: " + addResult);
        }
        Object nonEmptyResult = probeClass.getDeclaredMethod("hasAtoms").invoke(instance);
        if (!Boolean.TRUE.equals(nonEmptyResult)) {
            throw new IllegalStateException("Expected Set.size after add to be true, got: " + nonEmptyResult);
        }
        Object clearResult = probeClass.getDeclaredMethod("clearAtoms").invoke(instance);
        if (!Boolean.TRUE.equals(clearResult)) {
            throw new IllegalStateException("Expected Set.clear/size to stay statically callable, got: " + clearResult);
        }

        System.out.println("QinJvmStaticSetSizePropertySmokeTestMain OK");
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private Class<?> define(String binaryName, byte[] bytes) {
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
