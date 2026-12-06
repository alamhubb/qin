package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves the module-class java-sdk-js List.copyOf -> HashSet(Collection) ->
 * Arrays.stream(...).anyMatch guard used by generated Subhuti metadata.
 */
public final class QinJavaSdkCandidateGroupBranchIndexesModuleSmokeTestMain {
    private QinJavaSdkCandidateGroupBranchIndexesModuleSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path smokeRoot = Files.createTempDirectory("qin-java-sdk-candidate-group-smoke-");
        Files.writeString(smokeRoot.resolve("qin.config.js"), """
                export default {
                  name: "qin-java-sdk-candidate-group-smoke",
                  type: "library",
                  entry: "main.ts",
                  packageOverrides: {
                    "@qin/java-sdk-js": "%s"
                  }
                }
                """.formatted(jsPath(qinRoot.resolve("packages").resolve("qin-language")
                .resolve("generated").resolve("java-sdk-js"))), StandardCharsets.UTF_8);

        Object result = new QinJsPackageRunner().runModuleSource(smokeRoot, """
                import {
                  __QinJavaUtilArrayList,
                  __QinJavaUtilArrays,
                  __QinJavaUtilHashSet,
                  __QinJavaUtilList,
                  __qin_binary__,
                  __qin_collection_size__,
                  __qin_java_functional
                } from "@qin/java-sdk-js";

                function listOf(...values) {
                  const list = new __QinJavaUtilArrayList();
                  for (const value of values) list.add(value);
                  return list;
                }

                function invalid(input) {
                  const branchIndexes = __QinJavaUtilList.copyOf(input);
                  return (__qin_binary__("<", __qin_collection_size__(branchIndexes), 2.0)
                    || __qin_binary__("!=", new __QinJavaUtilHashSet(branchIndexes).size(), __qin_collection_size__(branchIndexes))
                    || __QinJavaUtilArrays.stream(branchIndexes).anyMatch(__qin_java_functional((index) => {
                      return (__qin_binary__("==", index, null) || __qin_binary__("<", index, 0.0));
                    })));
                }

                ({
                  valid: invalid(listOf(0, 1)),
                  duplicate: invalid(listOf(0, 0)),
                  negative: invalid(listOf(0, -1)),
                  withNull: invalid(listOf(0, null))
                });
                """, "java_sdk_candidate_group");
        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected smoke result object, got: " + result);
        }
        require(Boolean.FALSE.equals(map.get("valid")), "valid distinct branch indexes stay valid");
        require(Boolean.TRUE.equals(map.get("duplicate")), "duplicate branch indexes are rejected");
        require(Boolean.TRUE.equals(map.get("negative")), "negative branch indexes are rejected");
        require(Boolean.TRUE.equals(map.get("withNull")), "null branch indexes are rejected");
        System.out.println("QinJavaSdkCandidateGroupBranchIndexesModuleSmokeTestMain OK");
    }

    private static Path findQinRoot() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null) {
            if (Files.isDirectory(current.resolve("packages").resolve("qin-runtime-core"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Unable to locate Qin repository root");
    }

    private static String jsPath(Path path) {
        return path.toAbsolutePath().normalize().toString().replace("\\", "/");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
