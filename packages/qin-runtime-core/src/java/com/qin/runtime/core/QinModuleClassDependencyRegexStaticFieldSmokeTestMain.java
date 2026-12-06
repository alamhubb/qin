package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for Java-generated TS shape: a dependency module assigns a
 * declaration-class static field at top level and an importing module calls a
 * static method that reads the initialized field.
 */
public final class QinModuleClassDependencyRegexStaticFieldSmokeTestMain {
    private QinModuleClassDependencyRegexStaticFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path languageRoot = Path.of("packages", "qin-language").toAbsolutePath().normalize();
        Path root = languageRoot
                .resolve(".qin")
                .resolve("module-class-regex-static-field-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(root);
        Files.writeString(root.resolve("util.ts"), """
                import { __QinJavaUtilRegexPattern } from "@qin/java-sdk-js/regex/index.js";

                export class Util {
                  static __qin_field_SPECIAL_CHARS: __QinJavaUtilRegexPattern | null = null as any;

                  static escapeRegex(literal: string): string {
                    return Util.__qin_field_SPECIAL_CHARS.matcher(literal).replaceAll("\\\\$0");
                  }
                }

                Util.__qin_field_SPECIAL_CHARS = __QinJavaUtilRegexPattern.compile("[\\\\^$.|?*+()\\\\[\\\\]{}]");
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("tokens.ts"), """
                import { Util } from "./util.ts";

                Util.escapeRegex("a+b");
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                root.resolve("tokens.ts"),
                languageRoot,
                "probe.QinModuleClassDependencyRegexStaticFieldSmoke",
                "",
                root.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"a$0b".equals(result)) {
            throw new IllegalStateException("Expected regex-backed static field assignment, got: " + result);
        }
        System.out.println("QinModuleClassDependencyRegexStaticFieldSmokeTestMain OK");
    }
}
