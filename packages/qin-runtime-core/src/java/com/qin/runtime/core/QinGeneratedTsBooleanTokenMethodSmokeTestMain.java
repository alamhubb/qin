package com.qin.runtime.core;

import java.nio.file.Path;
import java.util.Map;

public final class QinGeneratedTsBooleanTokenMethodSmokeTestMain {
    private QinGeneratedTsBooleanTokenMethodSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        String probeSalt = args.length == 0 ? "default" : args[0];
        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import { __QinJavaLangBoolean } from "@qin/java-sdk-js";
                import { com_subhuti_struct_SubhutiMatchToken as SubhutiMatchToken } from "@qin/generated-qin-parser-ts/com/subhuti/struct/SubhutiMatchToken";

                const probeSalt = %s;
                const token = SubhutiMatchToken.builder()
                  .tokenName("Const")
                  .tokenTypeId(1)
                  .tokenValue("const")
                  .rowNum(2)
                  .columnStartNum(1)
                  .columnEndNum(5)
                  .index(7)
                  .hasLineBreakBefore(true)
                  .build();

                ({
                  booleanEqualsTrue: __QinJavaLangBoolean.TRUE.equals(true),
                  booleanEqualsFalse: __QinJavaLangBoolean.TRUE.equals(false),
                  rawLineBreakBefore: token.__qin_field_hasLineBreakBefore,
                  getterLineBreakBefore: token.getHasLineBreakBefore(),
                  methodLineBreakBefore: token.hasLineBreakBefore(),
                  probeSalt
                });
                """.formatted(QinJsPackageRunner.renderJsLiteral(probeSalt)),
                "generated_ts_boolean_token_method_smoke");

        Map<?, ?> facts = (Map<?, ?>) result;
        assertEquals(true, facts.get("booleanEqualsTrue"), "booleanEqualsTrue");
        assertEquals(false, facts.get("booleanEqualsFalse"), "booleanEqualsFalse");
        assertEquals(true, facts.get("rawLineBreakBefore"), "rawLineBreakBefore");
        assertEquals(true, facts.get("getterLineBreakBefore"), "getterLineBreakBefore");
        assertEquals(true, facts.get("methodLineBreakBefore"), "methodLineBreakBefore");
        System.out.println("QinGeneratedTsBooleanTokenMethodSmokeTestMain OK " + QinObjectJsonEncoder.toJson(result));
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (!expected.equals(actual)) {
            throw new IllegalStateException(label + " expected " + expected + ", got " + actual);
        }
    }
}
