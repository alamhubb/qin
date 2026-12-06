package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Proves dynamic calls prefer the source varargs method over a JVM synthetic
 * return-type bridge with the same erased parameter descriptor.
 */
public final class QinModuleClassSyntheticBridgeNoArgVarargsSmokeTestMain {
    private QinModuleClassSyntheticBridgeNoArgVarargsSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-module-class-synthetic-bridge-varargs-");
        Path entry = root.resolve("entry.ts");
        Files.writeString(entry, """
                class BridgeResult {
                  value: string = "ok"
                }

                class ParserBase {
                  Program(..._args: any[]): BridgeResult {
                    return new BridgeResult()
                  }
                }

                class Parser extends ParserBase {
                  Program(..._args: any[]): any {
                    return { value: "ok", count: _args.length }
                  }
                }

                const parser: any = new Parser()
                export const result = parser.Program()
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                root,
                "probe.QinModuleClassSyntheticBridgeNoArgVarargsSmoke",
                "synthetic-bridge-no-arg-varargs");
        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        Object value = map.get("value");
        Object count = map.get("count");
        if (!"ok".equals(value) || !(count instanceof Number number) || number.intValue() != 0) {
            throw new IllegalStateException("Expected source varargs method result, got: "
                    + QinObjectJsonEncoder.toJson(map));
        }
        System.out.println("QinModuleClassSyntheticBridgeNoArgVarargsSmokeTestMain OK");
    }
}
