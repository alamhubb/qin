package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves Java-generated TS List.set(index, value) resolves to the static JDK
 * List.set(int, Object) call instead of the dynamic array helper path.
 */
public final class QinJvmJavaListSetStaticSmokeTestMain {
    private QinJvmJavaListSetStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                class JavaListSetStaticNode {
                  value: string = "";
                  constructor(value: string) {
                    this.value = value;
                  }
                  text(): string {
                    return this.value;
                  }
                }
                class JavaListSetStaticProbe {
                  replace(): string {
                    let values: __QinJavaUtilList<JavaListSetStaticNode> = new __QinJavaUtilArrayList();
                    let index: number = 0;
                    values.add(new JavaListSetStaticNode("before"));
                    values.set(index, new JavaListSetStaticNode("after"));
                    return __qin_collection_get__(values, index).text();
                  }
                }
                class JavaListSetStaticOuter$State {
                  __qin_field_gateStepIndex: number | null = 0 as any;
                  constructor(gateStepIndex: number) {
                    this.__qin_field_gateStepIndex = gateStepIndex;
                  }
                  gateStepIndex(): number {
                    return this.__qin_field_gateStepIndex;
                  }
                }
                class JavaListSetStaticCompilerLikeProbe {
                  compare(): boolean {
                    let states: __QinJavaUtilList<JavaListSetStaticOuter$State> = new __QinJavaUtilArrayList();
                    let pending: __QinJavaUtilArrayDeque<number | null> = new __QinJavaUtilArrayDeque();
                    let activeOwners: __QinJavaUtilHashSet<number | null> = new __QinJavaUtilTreeSet();
                    states.add(new JavaListSetStaticOuter$State(3));
                    pending.addLast(0);
                    activeOwners.add(2);
                    let state: JavaListSetStaticOuter$State = __qin_collection_get__(states, pending.removeFirst());
                    return __qin_binary__("<", 0, state.gateStepIndex()) && __qin_binary__("<", 1, activeOwners.iterator().next());
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaListSetStaticProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing JavaListSetStaticProbe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("replace").invoke(instance);
            if (!"after".equals(result)) {
                throw new IllegalStateException("Unexpected List.set result: " + result);
            }
            Class<?> compilerLike = loader.loadClass("JavaListSetStaticCompilerLikeProbe");
            Object compilerLikeInstance = compilerLike.getDeclaredConstructor().newInstance();
            Object comparison = compilerLike.getDeclaredMethod("compare").invoke(compilerLikeInstance);
            if (!Boolean.TRUE.equals(comparison)) {
                throw new IllegalStateException("Unexpected compiler-like comparison result: " + comparison);
            }
            System.out.println("QinJvmJavaListSetStaticSmokeTestMain OK");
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
