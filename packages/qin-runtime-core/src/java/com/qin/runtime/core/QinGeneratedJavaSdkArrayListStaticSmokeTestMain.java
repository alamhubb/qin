package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinGeneratedJavaSdkArrayListStaticSmokeTestMain {
    private QinGeneratedJavaSdkArrayListStaticSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-generated-java-sdk-array-list-static-");
        Files.writeString(root.resolve("qin.config.js"), "{ \"name\": \"qin-generated-java-sdk-array-list-static\" }\n",
                StandardCharsets.UTF_8);

        Object result = new QinJsPackageRunner().runModuleSource(root, """
            import { __QinJavaUtilArrayList, __QinJavaUtilList } from "@qin/java-sdk-js/util/collections";

            const list = new __QinJavaUtilArrayList(["a"]);
            list.addAll(__QinJavaUtilList.of("b", "c"));
            list.size() + ":" + list.get(0) + ":" + list.get(2)
            """, "generated_java_sdk_array_list_static");

        if (!"3:a:c".equals(result)) {
            throw new IllegalStateException("Expected 3:a:c, got: " + result);
        }
        System.out.println("QinGeneratedJavaSdkArrayListStaticSmokeTestMain OK");
    }
}
