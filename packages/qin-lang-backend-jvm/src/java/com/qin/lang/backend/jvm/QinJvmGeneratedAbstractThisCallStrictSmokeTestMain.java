package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * Proves Java-generated TS that omits abstract prototype bodies can still
 * restore the static abstract slot needed by this.method(...) calls on JVM.
 */
public final class QinJvmGeneratedAbstractThisCallStrictSmokeTestMain {
    private QinJvmGeneratedAbstractThisCallStrictSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class GeneratedAbstractSlotCore {
                  enter(cacheKey: string): string {
                    return this.restoreFromCacheAndPrint(cacheKey, 1, false, true)
                  }

                  enterTyped(cacheKey: string): string {
                    const self: GeneratedAbstractSlotCore = this
                    return self.restoreFromCacheAndPrint(cacheKey, 1, false, true)
                  }
                }

                class GeneratedAbstractSlotChild extends GeneratedAbstractSlotCore {
                  restoreFromCacheAndPrint(
                    cacheKey: string,
                    displayDepth: number,
                    orBranchNeedNewLine: boolean,
                    isRoot: boolean
                  ): string {
                    return cacheKey
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> coreClass = loader.loadClass("GeneratedAbstractSlotCore");
            if (!Modifier.isAbstract(coreClass.getModifiers())) {
                throw new IllegalStateException("Generated abstract slot owner should be abstract");
            }
            if (!Modifier.isAbstract(coreClass.getDeclaredMethod(
                    "restoreFromCacheAndPrint",
                    String.class,
                    double.class,
                    boolean.class,
                    boolean.class).getModifiers())) {
                throw new IllegalStateException("restoreFromCacheAndPrint should be an abstract JVM method slot");
            }
            Class<?> childClass = loader.loadClass("GeneratedAbstractSlotChild");
            Object child = childClass.getConstructor().newInstance();
            Object result = coreClass.getMethod("enter", String.class).invoke(child, "cache-ok");
            if (!"cache-ok".equals(result)) {
                throw new IllegalStateException("Unexpected abstract this-call result: " + result);
            }
            Object typedResult = coreClass.getMethod("enterTyped", String.class).invoke(child, "typed-cache-ok");
            if (!"typed-cache-ok".equals(typedResult)) {
                throw new IllegalStateException("Unexpected abstract typed this-call result: " + typedResult);
            }
            System.out.println("QinJvmGeneratedAbstractThisCallStrictSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
        }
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
