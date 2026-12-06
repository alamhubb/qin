package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves declaration-class methods call relative named function imports through
 * the fixed ESM export slot instead of a bare local-name module ref.
 */
public final class QinModuleClassRelativeNamedFunctionImportSmokeTestMain {
    private QinModuleClassRelativeNamedFunctionImportSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String previousMode = System.getProperty("qin.dynamicSemanticMode");
        String previousSequential = System.getProperty("qin.moduleClass.sequential");
        System.setProperty("qin.dynamicSemanticMode", "error");
        System.setProperty("qin.moduleClass.sequential", "true");
        try {
            Path root = Files.createTempDirectory("qin-relative-named-function-import-");
            Path helper = root.resolve("helper.ts");
            Path consumer = root.resolve("consumer.ts");

            Files.writeString(helper, """
                    export function helper(value: any): any {
                      return value
                    }
                    """, StandardCharsets.UTF_8);
            Files.writeString(consumer, """
                    import { helper } from './helper.ts'

                    class Consumer {
                      run(): any {
                        return helper("ok")
                      }
                    }

                    export const result = new Consumer().run()
                    """, StandardCharsets.UTF_8);

            Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                    consumer,
                    root,
                    "probe.QinModuleClassRelativeNamedFunctionImportSmoke");
            if (!"ok".equals(result)) {
                throw new IllegalStateException("Expected imported helper result ok, got: " + result);
            }
            System.out.println("QinModuleClassRelativeNamedFunctionImportSmokeTestMain OK");
        } finally {
            if (previousMode == null) {
                System.clearProperty("qin.dynamicSemanticMode");
            } else {
                System.setProperty("qin.dynamicSemanticMode", previousMode);
            }
            if (previousSequential == null) {
                System.clearProperty("qin.moduleClass.sequential");
            } else {
                System.setProperty("qin.moduleClass.sequential", previousSequential);
            }
        }
    }
}
