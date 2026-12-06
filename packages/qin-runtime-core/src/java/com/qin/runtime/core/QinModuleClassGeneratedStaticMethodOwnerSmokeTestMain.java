package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves module-class compilation resolves imported generated class static
 * methods through the module declaration index instead of Class.forName.
 */
public final class QinModuleClassGeneratedStaticMethodOwnerSmokeTestMain {
    private QinModuleClassGeneratedStaticMethodOwnerSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path projectRoot = Path.of("packages", "qin-runtime-core", ".qin", "generated-static-owner-smoke")
                .toAbsolutePath()
                .normalize()
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(projectRoot);
        Files.writeString(projectRoot.resolve("BaseOwner.ts"), """
                export class BaseOwner {
                  inherited(value: string): string {
                    return "base:" + value;
                  }
                }
                """, StandardCharsets.UTF_8);
        Files.writeString(projectRoot.resolve("GeneratedOwner.ts"), """
                import { BaseOwner } from "./BaseOwner.ts";

                export class GeneratedOwner extends BaseOwner {
                  static make(): string {
                    return "ok";
                  }
                }
                """, StandardCharsets.UTF_8);
        Path entry = projectRoot.resolve("Entry.ts");
        Files.writeString(entry, """
                import { GeneratedOwner } from "./GeneratedOwner.ts";

                new GeneratedOwner().inherited("ok");
                GeneratedOwner.make();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                projectRoot,
                "probe.QinModuleClassGeneratedStaticMethodOwnerSmoke",
                "",
                projectRoot.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected generated static method result after inherited call, got: " + result);
        }
        System.out.println("QinModuleClassGeneratedStaticMethodOwnerSmokeTestMain OK");
    }
}
