package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for generated static-grammar helpers such as
 * SubhutiStaticGrammar.alt(...sequence) -> nodes(...sequence), where a
 * cross-module static rest call forwards the rest array and then iterates it.
 */
public final class QinModuleClassStaticRestForOfSmokeTestMain {
    private QinModuleClassStaticRestForOfSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of("packages", "qin-language")
                .toAbsolutePath()
                .normalize();
        Path probeDir = root
                .resolve(".qin")
                .resolve("module-class-static-rest-for-of-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Files.writeString(probeDir.resolve("helper.ts"), """
                import { __QinJavaUtilArrayList, __QinJavaUtilList } from "@qin/java-sdk-js"

                export class RestHelper {
                  static nodes(...sequence: any[]): any {
                    let nodes: any = new __QinJavaUtilArrayList(sequence.length)
                    let count = 0
                    for (const node of sequence) {
                      count++
                      nodes.add(node)
                    }
                    return count * 100 + __QinJavaUtilList.copyOf(nodes).size()
                  }

                  static alt(...sequence: any[]): any {
                    let direct: any = new __QinJavaUtilArrayList(0)
                    direct.add("left")
                    direct.add("right")
                    return direct.size() * 1000 + RestHelper.nodes(...sequence)
                  }
                }
                """, StandardCharsets.UTF_8);
        Path entry = probeDir.resolve("main.ts");
        Files.writeString(entry, """
                import { RestHelper } from "./helper.ts"

                RestHelper.alt("left", "right")
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "com.qin.runtime.generated.ModuleClassStaticRestForOfSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!(result instanceof Number number) || number.intValue() != 2202) {
            throw new IllegalStateException("Expected cross-module static rest/list count 2202, got: " + result);
        }
        System.out.println("QinModuleClassStaticRestForOfSmokeTestMain OK");
    }
}
