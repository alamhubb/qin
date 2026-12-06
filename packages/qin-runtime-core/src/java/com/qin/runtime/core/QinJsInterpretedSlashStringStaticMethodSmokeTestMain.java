package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJsInterpretedSlashStringStaticMethodSmokeTestMain {
    private QinJsInterpretedSlashStringStaticMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-interpreted-slash-static-");
        Files.writeString(root.resolve("qin.config.js"), "export default { name: \"qin-js-interpreted-slash-static\" };\n",
                StandardCharsets.UTF_8);
        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                """
                import { __QinJavaUtilRegexPattern } from "@qin/java-sdk-js";
                class TokenHost {
                  static addOperator(op, tokenName) {
                    return [__QinJavaUtilRegexPattern.quote(op), tokenName].join(":");
                  }
                }
                (() => TokenHost.addOperator("/", "Slash"))();
                """,
                "js_interpreted_slash_static");
        if (!"\\Q/\\E:Slash".equals(result)) {
            throw new IllegalStateException("Expected slash string static call, got: " + result);
        }
        System.out.println("QinJsInterpretedSlashStringStaticMethodSmokeTestMain OK");
    }
}
