package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJavaSdkSetInstanceofSmokeTestMain {
    private QinJavaSdkSetInstanceofSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-java-sdk-set-instanceof-");
        Files.writeString(
                root.resolve("qin.config.js"),
                "export default { name: \"qin-java-sdk-set-instanceof\" };\n",
                StandardCharsets.UTF_8);

        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                """
                import {
                  __qin_instanceof__,
                  __QinJavaUtilHashSet,
                  __QinJavaUtilSet,
                  __QinJavaUtilUnmodifiableSet
                } from "@qin/java-sdk-js";

                const fixed = __QinJavaUtilSet.of("token");
                const mutable = new __QinJavaUtilHashSet(fixed);
                let fixedCtorName = "";
                if (fixed.constructor) {
                  if (fixed.constructor.name) fixedCtorName = fixed.constructor.name;
                  else if (fixed.constructor.getSimpleName) fixedCtorName = fixed.constructor.getSimpleName();
                  else if (fixed.constructor.getName) fixedCtorName = fixed.constructor.getName();
                }
                [
                  __qin_instanceof__(fixed, __QinJavaUtilUnmodifiableSet),
                  __qin_instanceof__(fixed, __QinJavaUtilHashSet),
                  __qin_instanceof__(mutable, __QinJavaUtilHashSet),
                  fixed.size(),
                  mutable.size(),
                  typeof fixed,
                  fixedCtorName,
                  __QinJavaUtilUnmodifiableSet.name,
                  __QinJavaUtilHashSet.name,
                  typeof fixed.contains,
                  typeof fixed.size,
                  typeof fixed.isEmpty,
                  typeof fixed.toArray
                ].join(":");
                """,
                "java_sdk_set_instanceof");
        if (!"true:false:true:1:1:object::__QinJavaUtilUnmodifiableSet:HashSet:function:function:function:function".equals(result)) {
            throw new IllegalStateException("Expected Set instanceof helper result, got: " + result);
        }

        System.out.println("QinJavaSdkSetInstanceofSmokeTestMain OK");
    }
}
