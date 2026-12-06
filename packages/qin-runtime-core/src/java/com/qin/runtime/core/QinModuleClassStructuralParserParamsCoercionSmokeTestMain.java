package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * OVS parser params intentionally use a structural parser-param object and cast
 * it to Slime {@code ExpressionParams}. JVM module-class calls must coerce that
 * structural object into the generated Slime params class before invoking typed
 * parser methods.
 */
public final class QinModuleClassStructuralParserParamsCoercionSmokeTestMain {
    private QinModuleClassStructuralParserParamsCoercionSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path parserRoot = Path.of("packages", "qin-language", "generated", "qin-parser-ts")
                .toAbsolutePath()
                .normalize();
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-structural-parser-params-coercion-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import {
                  com_slime_parser_base_SlimeJavascriptParserBase$ExpressionParams,
                  com_slime_parser_base_SlimeJavascriptParserBase$StatementParams
                }
                  from "../../../com/slime/parser/base/SlimeJavascriptParserBase.ts";

                class OvsParserParams {
                  readonly __qin_structural_object__ = true;

                  constructor(
                    private readonly inEnabled: boolean,
                    private readonly yieldEnabled: boolean,
                    private readonly awaitEnabled: boolean,
                    private readonly returnEnabled: boolean = false
                  ) {}

                  __qin_in(): boolean { return this.inEnabled; }
                  __qin_yield(): boolean { return this.yieldEnabled; }
                  __qin_await(): boolean { return this.awaitEnabled; }
                  returnAllowed(): boolean { return this.returnEnabled; }
                }

                class ParamUser {
                  read(params: com_slime_parser_base_SlimeJavascriptParserBase$ExpressionParams): any {
                    if (params.__qin_in() && !params.__qin_yield() && params.__qin_await()) return "structural";
                    if (params.__qin_in() && !params.__qin_yield() && !params.__qin_await()) return "default";
                    return "bad";
                  }

                  readStatement(params: com_slime_parser_base_SlimeJavascriptParserBase$StatementParams): any {
                    if (params.__qin_yield() && !params.__qin_await() && params.returnAllowed()) return "statement";
                    return "bad-statement";
                  }
                }

                const user: any = new ParamUser();
                export const result = user.read(new OvsParserParams(true, false, true, false))
                  + "/" + user.readStatement(new OvsParserParams(true, true, false, true) as unknown as com_slime_parser_base_SlimeJavascriptParserBase$StatementParams)
                  + "/" + user.read(null as any);
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassStructuralParserParamsCoercionSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"structural/statement/default".equals(result)) {
            throw new IllegalStateException("Expected structural parser params coercion ok, got: " + result);
        }
        System.out.println("QinModuleClassStructuralParserParamsCoercionSmokeTestMain OK");
    }
}
