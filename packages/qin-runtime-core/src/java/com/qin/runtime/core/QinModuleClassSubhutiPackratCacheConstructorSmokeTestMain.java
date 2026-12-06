package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for generated SubhutiPackratCache constructor delegation in
 * Qin JVM module-class execution. The zero-arg and one-arg constructors must
 * both delegate to the initializing helper before cache methods are called.
 */
public final class QinModuleClassSubhutiPackratCacheConstructorSmokeTestMain {
    private QinModuleClassSubhutiPackratCacheConstructorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path parserRoot = Path.of("packages", "qin-language", "generated", "qin-parser-ts")
                .toAbsolutePath()
                .normalize();
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-packrat-cache-constructor-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_cache_SubhutiPackratCache as SubhutiPackratCache }
                  from "../../../com/subhuti/cache/SubhutiPackratCache.ts";

                const zeroArg = new SubhutiPackratCache();
                zeroArg.put("alpha", "zero");
                const zeroValue = zeroArg.get("alpha");
                if (!zeroValue.isPresent() || zeroValue.get() !== "zero") {
                  throw new Error("zero-arg constructor did not initialize cache");
                }

                const oneArg = new SubhutiPackratCache(16);
                oneArg.put("beta", "one");
                const oneValue = oneArg.get("beta");
                if (!oneValue.isPresent() || oneValue.get() !== "one") {
                  throw new Error("one-arg constructor did not initialize cache");
                }

                "ok";
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiPackratCacheConstructorSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected generated SubhutiPackratCache constructor smoke ok, got: "
                    + result);
        }
        System.out.println("QinModuleClassSubhutiPackratCacheConstructorSmokeTestMain OK");
    }
}
