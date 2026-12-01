package com.qin.runtime.core;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Verifies Java calls and framework metadata in the output of the normal Qin JVM build. */
public final class QinJavaJvmInteropSmokeTestMain {
    private QinJavaJvmInteropSmokeTestMain() {}

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-java-jvm-interop-");
        Path entry = Files.writeString(root.resolve("main.qin"), """
                import { Deprecated, Integer, Long, Double, String, NumberFormatException } from 'java:java.lang';
                import { BigDecimal } from 'java:java.math';
                import { Arrays, Base64 } from 'java:java.util';
                import { StandardCharsets } from 'java:java.nio.charset';
                import { GetMapping, RestController } from 'java:org.springframework.web.bind.annotation';

                @RestController
                class Parser {
                  constructor(public base: number) {}

                  @Deprecated
                  @GetMapping('/check')
                  read(value: string): number {
                    try { return Integer.parseInt(value, 16); }
                    catch (error) { return error instanceof NumberFormatException ? -1 : -2; }
                  }

                  values(): String[] { return new String('a,b').split(','); }
                  describe(input: String[]): string { return Arrays.toString(input); }
                }

                const parser = new Parser(16);
                const text = new String('123');
                const largeEven = Long.parseLong('9007199254740992');
                const largeOdd = Long.parseLong('9007199254740993');
                const nan = Double.parseDouble('NaN');
                const negativeZero = Double.parseDouble('-0.0');
                export const result = parser.base === 16
                    && parser.read('ff') === 255 && parser.read('xyz') === -1
                    && parser.describe(parser.values()) === '[a, b]'
                    && Base64.getEncoder().encodeToString(new String('abc').getBytes(StandardCharsets.UTF_8)) === 'YWJj'
                    && text.substring(1) === '23' && text.substring(0, 1) === '1'
                    && Long.toString(Long.parseLong('9007199254740993')) === '9007199254740993'
                    && Double.isNaN(nan) && nan !== nan && nan != nan
                    && largeEven !== largeOdd && largeEven != largeOdd
                    && largeEven === 9007199254740992 && largeOdd !== 9007199254740992
                    && negativeZero === 0 && negativeZero == 0
                    && 1 == '1' && 1 !== '1'
                    && [largeEven].includes(largeEven) && ![largeEven].includes(largeOdd)
                    && [nan].includes(nan)
                    && Integer.toString(new String('A').charAt(0)) === '65'
                    && new BigDecimal('0.10').add(new BigDecimal('0.20')).toPlainString() === '0.30';
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.JavaJvmInterop", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(Files.isRegularFile(build.classFile()), "Expected JVM class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinJavaJvmInteropSmokeTestMain.class.getClassLoader())) {
            Object result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            require(Boolean.TRUE.equals(result), "Java calls returned " + result);
            Class<?> parser = Class.forName("Parser", true, loader);
            require(parser.isAnnotationPresent(RestController.class), "Spring class annotation");
            var read = parser.getMethod("read", String.class);
            require(read.isAnnotationPresent(Deprecated.class), "Java method annotation");
            require(List.of(read.getAnnotation(GetMapping.class).value()).equals(List.of("/check")),
                    "Spring annotation value");
            require(parser.getMethod("values").getReturnType() == Object[].class, "Qin array return descriptor");
            require(parser.getMethod("describe", Object[].class).getReturnType() == String.class,
                    "Qin array parameter descriptor");
            Object instance = parser.getConstructor(double.class).newInstance(10.0);
            require(parser.getField("base").getDouble(instance) == 10.0, "Java constructor and primitive field");
            Object[] values = (Object[]) parser.getMethod("values").invoke(instance);
            require(List.of(values).equals(List.of("a", "b")), "Java string values in Qin array");
            require("[a, b]".equals(parser.getMethod("describe", Object[].class).invoke(instance,
                    (Object) new String[] {"a", "b"})), "Java array argument through Qin");
        }
        System.out.println("QinJavaJvmInteropSmokeTestMain passed Java runtime and JVM metadata checks.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
