package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for zero-argument calls into generated JS class methods that
 * lower TypeScript rest parameters to a single JVM varargs array parameter.
 */
public final class QinModuleClassGeneratedJsNoArgVarargsSmokeTestMain {
    private QinModuleClassGeneratedJsNoArgVarargsSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-generated-js-no-arg-varargs-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class Holder {
                  value(...__qin_args: any[]): any {
                    return __qin_args.length;
                  }
                }

                export const result = new Holder().value();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassGeneratedJsNoArgVarargsSmoke",
                "generated-js-no-arg-varargs");
        if (!(result instanceof Number number) || number.intValue() != 0) {
            throw new IllegalStateException("Expected generated rest-arg method to receive zero args, got: "
                    + QinObjectJsonEncoder.toJson(result));
        }
        System.out.println("QinModuleClassGeneratedJsNoArgVarargsSmokeTestMain OK");
    }
}
