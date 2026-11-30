package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Checks that a typed Qin factory remains typed at a declaration constructor call. */
public final class QinTypedFactoryConstructorSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-typed-factory-");
        Files.writeString(root.resolve("types.qin"), """
                export class FactoryValue {
                    text: string;
                    constructor(text: string) { this.text = text; }
                }
                export function makeValue(): FactoryValue { return new FactoryValue("imported"); }
                export const MASK: number = 4;
                export const ENABLED: boolean = true;
                export function count(): number { return 3; }
                """, StandardCharsets.UTF_8);
        Files.writeString(root.resolve("entry.qin"), """
                import { FactoryValue, makeValue, count, MASK, ENABLED } from "./types.qin";
                function localValue(): FactoryValue { return new FactoryValue("local"); }
                class ValueHolder {
                    value: FactoryValue;
                    constructor(value: FactoryValue) { this.value = value; }
                }
                class FactoryCaller {
                    constructor() { makeValue(); }
                    imported(): string { return new ValueHolder(makeValue()).value.text; }
                    local(): string { return new ValueHolder(localValue()).value.text; }
                    shadow(makeValue: () => string): string { return makeValue(); }
                    localShadow(): string {
                        const makeValue: any = () => "local-shadow";
                        return makeValue();
                    }
                    numeric(): number { return new NumericHolder(count(), ENABLED).value + new NumericHolder(MASK, ENABLED).value; }
                }
                class NumericHolder {
                    value: number;
                    constructor(value: number, enabled: boolean) { this.value = enabled ? value : 0; }
                }
                const caller: FactoryCaller = new FactoryCaller();
                export const result = caller.imported() + "/" + caller.local()
                    + "/" + caller.shadow(() => "shadow") + "/" + caller.localShadow() + "/" + caller.numeric();
                """, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(root.resolve("entry.qin"), root,
                        "probe.QinTypedFactoryConstructor", "typed-factory-v1");
        if (!"imported/local/shadow/local-shadow/7".equals(result)) {
            throw new AssertionError("Unexpected factory constructor result " + result);
        }
        Files.writeString(root.resolve("wrong.qin"), """
                import { FactoryValue } from "./types.qin";
                class OtherValue { }
                function wrongValue(): OtherValue { return new OtherValue(); }
                class StrictHolder {
                    constructor(value: FactoryValue) { }
                }
                class InvalidCaller {
                    invalid(): StrictHolder { return new StrictHolder(wrongValue()); }
                }
                export const result = new InvalidCaller().invalid();
                """, StandardCharsets.UTF_8);
        try {
            new QinInMemoryJvmRunner(new QinSlimeCfaCompiler()).compileAndRunModuleClasses(
                    root.resolve("wrong.qin"), root, "probe.QinWrongFactoryConstructor", "wrong-factory-v1");
            throw new AssertionError("A factory with a different declared class was accepted");
        } catch (IllegalArgumentException expected) {
            if (!expected.getMessage().contains("StrictHolder")) {
                throw expected;
            }
        }
        System.out.println("QinTypedFactoryConstructorSmokeTestMain OK");
    }
}
