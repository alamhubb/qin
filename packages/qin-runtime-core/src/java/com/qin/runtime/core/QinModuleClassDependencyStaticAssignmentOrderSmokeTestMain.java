package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for ESM module-class execution order when a dependency module
 * assigns a declaration-class static field at top level, reads it from a
 * same-module top-level IIFE, and an importer reads the warmed export.
 */
public final class QinModuleClassDependencyStaticAssignmentOrderSmokeTestMain {
    private QinModuleClassDependencyStaticAssignmentOrderSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-static-assignment-order-");
        Files.writeString(root.resolve("qin.config.js"), "{ \"name\": \"module-class-static-assignment-order\" }\n",
                StandardCharsets.UTF_8);
        Files.writeString(root.resolve("util.ts"), """
                export class Util {
                  static __qin_field_TOKENS: any = null as any;
                }

                Util.__qin_field_TOKENS = "ok";
                export const warmed = (() => {
                  return Util.__qin_field_TOKENS.toString();
                })();
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("tokens.ts"), """
                import { warmed } from "./util.ts";

                warmed;
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                root.resolve("tokens.ts"),
                root,
                "probe.QinModuleClassDependencyStaticAssignmentOrderSmoke",
                "",
                root.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected dependency static assignment before importer top-level call, got: "
                    + result);
        }
        runGeneratedSdkListStaticFieldSmoke();
        System.out.println("QinModuleClassDependencyStaticAssignmentOrderSmokeTestMain OK");
    }

    private static void runGeneratedSdkListStaticFieldSmoke() throws Exception {
        Path languageRoot = Path.of("packages", "qin-language").toAbsolutePath().normalize();
        Path root = languageRoot
                .resolve(".qin")
                .resolve("module-class-static-assignment-order-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(root);
        Files.writeString(root.resolve("util.ts"), """
                import { __QinJavaUtilArrayList } from "@qin/java-sdk-js";

                export class Util {
                  static __qin_field_TOKENS: any = null as any;

                  static addToken(): any {
                    Util.__qin_field_TOKENS.add("token");
                    return Util.__qin_field_TOKENS.contains("token");
                  }
                }

                Util.__qin_field_TOKENS = new __QinJavaUtilArrayList();
                export const warmed = (() => {
                  return Util.addToken();
                })();
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("tokens.ts"), """
                import { warmed } from "./util.ts";

                warmed;
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                root.resolve("tokens.ts"),
                languageRoot,
                "probe.QinModuleClassGeneratedSdkListStaticFieldSmoke",
                "",
                root.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected generated SDK list static field to contain token, got: "
                    + result);
        }
    }
}
