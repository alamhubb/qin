package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import com.qin.lang.runtime.JavaEsmGlobal;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJavaExactNumberStringSmokeTestMain {
    public static void main(String[] args) throws Exception {
        BigInteger maximum = BigInteger.ONE.shiftLeft(256).subtract(BigInteger.ONE);
        check(maximum.toString(), call(maximum));
        check(maximum.toString(16), call(maximum, 16));
        check(maximum.negate().toString(), call(maximum.negate()));
        BigDecimal decimal = new BigDecimal("9007199254740993.12345678901234567890");
        check(decimal.toString(), call(decimal));
        check("12.5", call(12.5));
        check("ff", call(255.0, 16));
        check("1.25", JavaEsmGlobal.__qin_call_method_array__(1.25, "toFixed", new Object[] {2}));
        String source = """
                import { BigInteger, BigDecimal } from "java:java.math";
                class Numbers {
                    exact(): string {
                        const maximum: BigInteger = BigInteger.ONE.shiftLeft(256).subtract(BigInteger.ONE);
                        return maximum.toString() + "/" + maximum.toString(16);
                    }
                    decimal(): string { return new BigDecimal("9007199254740993.12345678901234567890").toString(); }
                }
                const maximum = BigInteger.ONE.shiftLeft(256).subtract(BigInteger.ONE);
                export const result = maximum.toString() + "/" + maximum.toString(16)
                    + "/" + new Numbers().exact() + "/" + new Numbers().decimal();
                """;
        Path root = Files.createTempDirectory("qin-java-exact-number-string-");
        Path entry = root.resolve("entry.qin");
        Files.writeString(entry, source, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(entry, root, "probe.QinJavaExactNumberString", "exact-number-string-v1");
        String pair = maximum.toString() + "/" + maximum.toString(16);
        check(pair + "/" + pair + "/" + decimal, result);
        System.out.println("QinJavaExactNumberStringSmokeTestMain OK");
    }

    private static Object call(Number value, Object... arguments) {
        return JavaEsmGlobal.__qin_call_method_array__(value, "toString", arguments);
    }

    private static void check(String expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError("Expected " + expected + ", got " + actual);
    }
}
