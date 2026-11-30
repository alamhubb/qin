package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Checks subtype-specific collection constructors through the module-class path. */
public final class QinJavaCopyConstructorSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-copy-constructor-");
        Path entry = root.resolve("entry.qin");
        Files.writeString(entry, """
                import { TreeMap, TreeSet } from "java:java.util";
                class Copies {
                    value(): string {
                        const original: TreeMap<string, string> = new TreeMap();
                        original.put("key", "original");
                        const copy: TreeMap<string, string> = new TreeMap(original);
                        original.put("key", "changed");
                        const keys: TreeSet<string> = new TreeSet();
                        keys.add("set");
                        const copiedKeys: TreeSet<string> = new TreeSet(keys);
                        keys.clear();
                        return copy.get("key") + "/" + copiedKeys.first();
                    }
                }
                export const result = new Copies().value();
                """, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(entry, root, "probe.QinJavaCopyConstructor", "copy-constructor-v1");
        if (!"original/set".equals(String.valueOf(result))) {
            throw new AssertionError("Unexpected collection copy result " + result);
        }
        System.out.println("QinJavaCopyConstructorSmokeTestMain OK");
    }
}
