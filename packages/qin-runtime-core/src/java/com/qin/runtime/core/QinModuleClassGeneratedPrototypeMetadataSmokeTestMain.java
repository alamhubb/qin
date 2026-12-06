package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves module-class execution preserves generated JS class prototype metadata
 * such as Record runtime tags on direct JVM declaration classes.
 */
public final class QinModuleClassGeneratedPrototypeMetadataSmokeTestMain {
    private QinModuleClassGeneratedPrototypeMetadataSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-prototype-metadata-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class Foo {
                  constructor() {
                  }
                }

                Foo.__qinJavaRecordClass = "demo.Foo"
                Foo.prototype.__qinJavaRecordClass = Foo.__qinJavaRecordClass

                const instance = new Foo()
                export const result = instance.__qinJavaRecordClass
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassGeneratedPrototypeMetadataSmoke",
                "prototype-metadata");
        if (!"demo.Foo".equals(result)) {
            throw new IllegalStateException("Expected prototype metadata demo.Foo, got: " + result);
        }
        System.out.println("QinModuleClassGeneratedPrototypeMetadataSmokeTestMain OK");
    }
}
