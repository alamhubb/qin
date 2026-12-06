package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves a generated declaration method reading {@code this.field} prefers the
 * owning class field over a JavaBean-shaped getter with the same property name.
 */
public final class QinModuleClassThisFieldGetterCollisionSmokeTestMain {
    private QinModuleClassThisFieldGetterCollisionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-this-field-getter-collision-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class GetterFieldCollision {
                  cssStyles: any = "field-value";

                  getCssStyles(): any {
                    return this.cssStyles;
                  }
                }

                export const result = new GetterFieldCollision().getCssStyles();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassThisFieldGetterCollisionSmoke",
                "this-field-getter-collision");
        if (!"field-value".equals(result)) {
            throw new IllegalStateException("Expected direct field value, got: " + result);
        }
        System.out.println("QinModuleClassThisFieldGetterCollisionSmokeTestMain OK");
    }
}
