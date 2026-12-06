package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrProgram;

import java.util.Map;

/**
 * Proves the generated CandidateGroupDefinition branch-index guard preserves
 * Java HashSet(Collection) and Stream.anyMatch semantics after List.copyOf has
 * already produced a static list value.
 */
public final class QinJvmJavaCandidateGroupBranchIndexesSmokeTestMain {
    private QinJvmJavaCandidateGroupBranchIndexesSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String source = """
                import {
                  __QinJavaUtilArrayList,
                  __QinJavaUtilArrays,
                  __QinJavaUtilHashSet,
                  __QinJavaUtilList,
                  __qin_binary__,
                  __qin_java_functional
                } from "@qin/java-sdk-js";

                class JavaCandidateGroupBranchIndexesProbe {
                  isInvalid(input: __QinJavaUtilList<number | null>): boolean {
                    let branchIndexes: __QinJavaUtilList<number | null> = input;
                    return (__qin_binary__("<", __qin_collection_size__(branchIndexes), 2.0)
                        || __qin_binary__("!=", new __QinJavaUtilHashSet(branchIndexes).size(), __qin_collection_size__(branchIndexes))
                        || __QinJavaUtilArrays.stream(branchIndexes).anyMatch(__qin_java_functional((index) => {
                          return (__qin_binary__("==", index, null) || __qin_binary__("<", index, 0.0));
                        })));
                  }

                  check(): boolean {
                    let valid: __QinJavaUtilList<number | null> = new __QinJavaUtilArrayList();
                    valid.add(0);
                    valid.add(1);
                    let duplicate: __QinJavaUtilList<number | null> = new __QinJavaUtilArrayList();
                    duplicate.add(0);
                    duplicate.add(0);
                    let negative: __QinJavaUtilList<number | null> = new __QinJavaUtilArrayList();
                    negative.add(0);
                    negative.add(-1);
                    let withNull: __QinJavaUtilList<number | null> = new __QinJavaUtilArrayList();
                    withNull.add(0);
                    withNull.add(null);
                    return !this.isInvalid(valid)
                        && this.isInvalid(duplicate)
                        && this.isInvalid(negative)
                        && this.isInvalid(withNull);
                  }
                }
                """;
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        System.setProperty("qin.dynamicSemanticMode", "error");
        try {
            QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
            QinIrClassDeclaration declaration = program.classDeclarations().stream()
                    .filter(candidate -> "JavaCandidateGroupBranchIndexesProbe".equals(candidate.binaryName()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing probe declaration"));
            Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
            ByteArrayClassLoader loader = new ByteArrayClassLoader(compiled);
            Class<?> defined = loader.loadClass(declaration.binaryName());
            Object instance = defined.getDeclaredConstructor().newInstance();
            Object result = defined.getDeclaredMethod("check").invoke(instance);
            if (!Boolean.TRUE.equals(result)) {
                throw new IllegalStateException("Unexpected CandidateGroup branch-index result: " + result);
            }
            System.out.println("QinJvmJavaCandidateGroupBranchIndexesSmokeTestMain OK");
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
