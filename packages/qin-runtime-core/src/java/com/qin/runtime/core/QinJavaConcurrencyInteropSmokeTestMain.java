package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Exercises Java overloads and callbacks through the normal Qin module compiler. */
public final class QinJavaConcurrencyInteropSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-java-concurrency-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                import { Duration } from "java:java.time";
                import { HttpClient, HttpResponse } from "java:java.net.http";
                import { Callable, Executors, TimeUnit } from "java:java.util.concurrent";
                import { AtomicBoolean, AtomicInteger } from "java:java.util.concurrent.atomic";
                import { ArrayList, Comparator } from "java:java.util";
                import { BigDecimal } from "java:java.math";
                import { String, IllegalStateException } from "java:java.lang";
                const guard = new AtomicBoolean(false);
                const ticks = new AtomicInteger(0);
                const executor = Executors.newSingleThreadScheduledExecutor();
                const callable: Callable<number> = () => 17;
                function verify(): string {
                let output = "";
                const decimal = new BigDecimal("432.123456789012345678");
                if (decimal.toPlainString() != "432.123456789012345678") {
                    throw new IllegalStateException("BigDecimal constructor lost precision");
                }
                const values = new ArrayList();
                values.add("z");
                values.add("a");
                values.sort(Comparator.comparing(value => value));
                if (values.get(0) != "a") {
                    throw new IllegalStateException("Java Comparator sort failed");
                }
                const client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
                client.shutdownNow();
                if (!client.awaitTermination(Duration.ofSeconds(2))) {
                    throw new IllegalStateException("HTTP client did not terminate");
                }
                try {
                    const first = executor.submit(() => 7);
                    const second = executor.submit(callable);
                    const empty = executor.submit(() => { ticks.incrementAndGet(); });
                    const value = executor.submit(() => { return 11; });
                    const failed = executor.submit(() => { throw new IllegalStateException("expected"); });
                    let propagated = false;
                    try { failed.get(); } catch (error) { propagated = true; }
                    const recurring = executor.scheduleWithFixedDelay(() => { ticks.incrementAndGet(); }, 0, 10, TimeUnit.MILLISECONDS);
                    const observed = executor.schedule(() => ticks.get(), 50, TimeUnit.MILLISECONDS);
                    output = guard.compareAndSet(false, true) + "," + Duration.ofSeconds(3).toMillis()
                        + "," + (HttpResponse.BodyHandlers.ofString() != null)
                        + "," + first.get() + "," + second.get() + "," + (empty.get() == null)
                        + "," + value.get() + "," + propagated + "," + (observed.get() > 1)
                        + "," + recurring.cancel(true) + "," + String.valueOf(12);
                } finally {
                    executor.shutdownNow();
                    output += "," + executor.awaitTermination(2, TimeUnit.SECONDS);
                }
                return output;
                }
                verify();
                """, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry, root, "com.qin.runtime.generated.JavaConcurrencySmoke",
                System.getProperty("java.class.path"));
        String expected = "true,3000,true,7,17,true,11,true,true,true,12.0,true";
        if (!expected.equals(String.valueOf(result))) {
            throw new AssertionError("Unexpected Java interop result " + result);
        }
        System.out.println("QinJavaConcurrencyInteropSmokeTestMain passed");
    }
}
