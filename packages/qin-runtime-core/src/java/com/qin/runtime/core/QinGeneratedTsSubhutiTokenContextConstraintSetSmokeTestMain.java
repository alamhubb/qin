package com.qin.runtime.core;

import java.nio.file.Path;

public final class QinGeneratedTsSubhutiTokenContextConstraintSetSmokeTestMain {
    private QinGeneratedTsSubhutiTokenContextConstraintSetSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        Object guardResult = new QinJsPackageRunner().runModuleSource(root, """
                import {
                  __qin_instanceof__,
                  __QinJavaUtilSet,
                  __QinJavaUtilUnmodifiableSet
                } from "@qin/java-sdk-js";

                const disallowed = __QinJavaUtilSet.of("IdentifierName", "RParen");
                [
                  __qin_instanceof__(disallowed, __QinJavaUtilUnmodifiableSet),
                  disallowed.size(),
                  typeof disallowed.contains,
                  typeof disallowed.size,
                  typeof disallowed.isEmpty,
                  typeof disallowed.toArray,
                  __QinJavaUtilUnmodifiableSet.name
                ].join("|");
                """, "generated_ts_subhuti_token_context_constraint_set_guard");
        System.out.println("SubhutiTokenContextConstraint Set guard diagnostic: " + guardResult);
        if (!"true|2|function|function|function|function|__QinJavaUtilUnmodifiableSet"
                .equals(String.valueOf(guardResult))) {
            throw new IllegalStateException("Unexpected SubhutiTokenContextConstraint Set guard result: "
                    + guardResult);
        }

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import {
                  __qin_instanceof__,
                  __QinJavaUtilSet,
                  __QinJavaUtilUnmodifiableSet
                } from "@qin/java-sdk-js";
                import {
                  com_subhuti_struct_SubhutiTokenContextConstraint as SubhutiTokenContextConstraint
                } from "@qin/generated-qin-parser-ts/com/subhuti/struct/SubhutiTokenContextConstraint.ts";

                const disallowed = __QinJavaUtilSet.of("IdentifierName", "RParen");
                const built = SubhutiTokenContextConstraint.builder()
                  .notAfter(disallowed)
                  .build();
                [
                  __qin_instanceof__(disallowed, __QinJavaUtilUnmodifiableSet),
                  built.notAfter().size(),
                  built.onlyAtStart(),
                  built.onlyAtLineStart()
                ].join("|");
                """, "generated_ts_subhuti_token_context_constraint_set");
        if (!"true|2|false|false".equals(String.valueOf(result))) {
            throw new IllegalStateException("Unexpected SubhutiTokenContextConstraint Set result: " + result);
        }
        System.out.println("QinGeneratedTsSubhutiTokenContextConstraintSetSmokeTestMain OK");
    }
}
