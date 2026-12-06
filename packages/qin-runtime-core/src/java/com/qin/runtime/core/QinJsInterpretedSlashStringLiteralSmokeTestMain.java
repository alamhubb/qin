package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJsInterpretedSlashStringLiteralSmokeTestMain {
    private QinJsInterpretedSlashStringLiteralSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-interpreted-slash-string-");
        Files.writeString(root.resolve("qin.config.js"), "export default { name: \"qin-js-interpreted-slash-string\" };\n",
                StandardCharsets.UTF_8);
        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                """
                const slash = (() => "/")();
                const regex = (() => /\\//)();
                [slash, typeof slash, regex.test(slash)].join(":");
                """,
                "js_interpreted_slash_string");
        if (!"/:string:true".equals(result)) {
            throw new IllegalStateException("Expected interpreted slash string to stay a string, got: " + result);
        }
        System.out.println("QinJsInterpretedSlashStringLiteralSmokeTestMain OK");
    }
}
