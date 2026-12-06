package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJavaSdkIntegerInstanceofSmokeTestMain {
    private QinJavaSdkIntegerInstanceofSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-java-sdk-integer-instanceof-");
        Files.writeString(
                root.resolve("qin.config.js"),
                "export default { name: \"qin-java-sdk-integer-instanceof\" };\n",
                StandardCharsets.UTF_8);

        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                """
                import { __qin_instanceof__, __QinJavaLangInteger } from "@qin/java-sdk-js";

                __qin_instanceof__(3, __QinJavaLangInteger)
                  && !__qin_instanceof__(3.5, __QinJavaLangInteger)
                  && !__qin_instanceof__("3", __QinJavaLangInteger);
                """,
                "java_sdk_integer_instanceof");
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected Integer instanceof helper to return true, got: " + result);
        }

        System.out.println("QinJavaSdkIntegerInstanceofSmokeTestMain OK");
    }
}
