package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinOvsStaticPlanNameProbeMain {
    private QinOvsStaticPlanNameProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import OvsParser from "ovs-compiler/src/parser/OvsParser.ts";

                const parser = new OvsParser("div { }");
                const plan = parser.staticGrammarPlan().staticRuleInvocationPlan(0, 0);
                ({
                  ruleNames: parser.staticGrammarPlan().staticRuleNamesById ? parser.staticGrammarPlan().staticRuleNamesById() : null,
                  planRuleName: plan.ruleName(),
                  planInvocationId: plan.invocationId(),
                  planRuleId: plan.ruleId(),
                  planVariantId: plan.variantId(),
                  planNullable: plan.nullable()
                });
                """, "ovs_static_plan_name_probe");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        System.out.println("QinOvsStaticPlanNameProbeMain OK " + map);
    }
}
