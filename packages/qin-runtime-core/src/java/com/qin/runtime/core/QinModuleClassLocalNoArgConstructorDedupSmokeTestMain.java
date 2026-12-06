package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinModuleClassLocalNoArgConstructorDedupSmokeTestMain {
    private QinModuleClassLocalNoArgConstructorDedupSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-local-no-arg-constructor-dedup-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class BaseConsumer {
                  constructor() {
                  }

                  value(): number {
                    return 41;
                  }
                }

                class ChildConsumer extends BaseConsumer {
                  plusOne(): number {
                    return this.value() + 1;
                  }
                }

                export const result = new ChildConsumer().plusOne();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassLocalNoArgConstructorDedupSmoke",
                "local-no-arg-constructor-dedup");
        if (!(result instanceof Number number) || number.intValue() != 42) {
            throw new IllegalStateException("Expected child no-arg constructor result 42, got: "
                    + QinObjectJsonEncoder.toJson(result));
        }
        System.out.println("QinModuleClassLocalNoArgConstructorDedupSmokeTestMain OK");
    }
}
