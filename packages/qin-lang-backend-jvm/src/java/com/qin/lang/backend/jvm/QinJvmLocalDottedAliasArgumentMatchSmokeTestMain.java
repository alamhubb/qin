package com.qin.lang.backend.jvm;

import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrParameter;
import com.qin.lang.ir.QinIrTypeRef;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * Proves local generated-class matching treats Java dotted and generated
 * underscore binary names as the same declaration-index owner.
 */
public final class QinJvmLocalDottedAliasArgumentMatchSmokeTestMain {
    private QinJvmLocalDottedAliasArgumentMatchSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        String generatedRuleKey = "com_subhuti_parser_SubhutiAdaptiveDecisionGraph$RuleKey";
        String javaRuleKey = "com.subhuti.parser.SubhutiAdaptiveDecisionGraph$RuleKey";
        QinIrClassDeclaration ruleKey = new QinIrClassDeclaration(
                null,
                generatedRuleKey,
                null,
                List.of(),
                List.of(),
                List.of());
        QinIrParameter parameter = new QinIrParameter("key", QinIrTypeRef.classType(generatedRuleKey), List.of());
        QinJvmDeclarationClassEmitter emitter = new QinJvmDeclarationClassEmitter();
        Method matchScore = QinJvmDeclarationClassEmitter.class.getDeclaredMethod(
                "localMethodMatchScore",
                List.class,
                List.class,
                List.class,
                Map.class);
        matchScore.setAccessible(true);
        int score = (Integer) matchScore.invoke(
                emitter,
                List.of(parameter),
                List.of(QinIrTypeRef.classType(javaRuleKey)),
                null,
                Map.of(generatedRuleKey, ruleKey));
        if (score < 0) {
            throw new IllegalStateException("Expected dotted Java owner to match generated underscore owner");
        }

        System.out.println("QinJvmLocalDottedAliasArgumentMatchSmokeTestMain OK");
    }
}
