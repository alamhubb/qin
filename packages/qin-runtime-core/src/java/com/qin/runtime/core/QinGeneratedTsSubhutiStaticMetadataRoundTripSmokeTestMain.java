package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinGeneratedTsSubhutiStaticMetadataRoundTripSmokeTestMain {
    private QinGeneratedTsSubhutiStaticMetadataRoundTripSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path qinRoot = findQinRoot();
        Path generatedRoot = qinRoot.resolve("packages")
                .resolve("qin-language")
                .resolve("generated")
                .resolve("qin-parser-ts");
        if (!Files.isRegularFile(generatedRoot.resolve("com").resolve("subhuti").resolve("parser")
                .resolve("SubhutiStaticGrammarPlan.ts"))) {
            throw new IllegalStateException("Expected generated Qin parser TS at " + generatedRoot);
        }

        Path smokeRoot = Files.createTempDirectory("qin-generated-ts-subhuti-static-metadata-roundtrip-");
        Files.writeString(smokeRoot.resolve("qin.config.js"), """
                export default {
                  name: "qin-generated-ts-subhuti-static-metadata-roundtrip",
                  type: "library",
                  entry: "main.ts",
                  packageOverrides: {
                    "@qin/generated-qin-parser-ts": "%s",
                    "@qin/java-sdk-js": "%s"
                  }
                }
                """.formatted(
                jsPath(generatedRoot),
                jsPath(generatedRoot.getParent().resolve("java-sdk-js"))),
                StandardCharsets.UTF_8);

        Object result = new QinJsPackageRunner().runModuleSource(smokeRoot, """
                import {
                  __QinJavaUtilHashMap,
                  __QinJavaUtilList
                } from "@qin/java-sdk-js";
                import {
                  com_subhuti_struct_LexerMode as LexerMode
                } from "@qin/generated-qin-parser-ts/com/subhuti/struct/LexerMode.ts";
                import {
                  com_subhuti_parser_SubhutiAdaptiveDecisionGraph$Kind as AdaptiveKind,
                  com_subhuti_parser_SubhutiAdaptiveDecisionGraph$ContinuationFrame as ContinuationFrame,
                  com_subhuti_parser_SubhutiAdaptiveDecisionGraph$ContinuationStart as ContinuationStart
                } from "@qin/generated-qin-parser-ts/com/subhuti/parser/SubhutiAdaptiveDecisionGraph.ts";
                import {
                  com_subhuti_parser_SubhutiCrossRulePrefixPlan$FrameKind as FrameKind
                } from "@qin/generated-qin-parser-ts/com/subhuti/parser/SubhutiCrossRulePrefixPlan.ts";
                import {
                  com_subhuti_parser_SubhutiStaticGrammarPlan as SubhutiStaticGrammarPlan,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$Kind as DecisionKind,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$DecisionAvailability as DecisionAvailability,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$StaticDispatchBlocker as StaticDispatchBlocker,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$DynamicCandidateReason as DynamicCandidateReason,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$CompiledLookaheadKind as CompiledLookaheadKind,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$CompiledLlkNodeDefinition as CompiledLlkNodeDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$CompiledLlkEdgeDefinition as CompiledLlkEdgeDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$CompiledLookaheadDefinition as CompiledLookaheadDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$BranchDefinition as BranchDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$SharedPrefixDefinition as SharedPrefixDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$CandidateGroupDefinition as CandidateGroupDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$CrossRuleTokenDefinition as CrossRuleTokenDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$CrossRuleFrontierDefinition as CrossRuleFrontierDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$AdaptiveGraphNodeDefinition as AdaptiveGraphNodeDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$AdaptiveGraphDefinition as AdaptiveGraphDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteInstructionKind as FiniteInstructionKind,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteTokenClassDefinition as FiniteTokenClassDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteMatchEdgeDefinition as FiniteMatchEdgeDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteRuleReferenceDefinition as FiniteRuleReferenceDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteFrameDefinition as FiniteFrameDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteGateDefinition as FiniteGateDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteCallPrefixDefinition as FiniteCallPrefixDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteInstructionDefinition as FiniteInstructionDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$FiniteDecisionProgramDefinition as FiniteDecisionProgramDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$DecisionDefinition as DecisionDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$AnalysisDefinition as AnalysisDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$InvocationDefinition as InvocationDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$CoverageDefinition as CoverageDefinition,
                  com_subhuti_parser_SubhutiStaticGrammarPlan$StaticMetadata as StaticMetadata
                } from "@qin/generated-qin-parser-ts/com/subhuti/parser/SubhutiStaticGrammarPlan.ts";

                const defaultMode = LexerMode.__qin_field_DEFAULT_MODE;
                function list(...values) { return values; }
                const emptyList = list();
                const lookahead = new CompiledLookaheadDefinition(
                  CompiledLookaheadKind.__qin_field_LL1,
                  list(defaultMode),
                  list(list(0), list(1)),
                  list(0, 1),
                  emptyList,
                  emptyList,
                  emptyList,
                  emptyList
                );
                const terminalLookahead = new CompiledLookaheadDefinition(
                  CompiledLookaheadKind.__qin_field_LLK,
                  list(defaultMode),
                  emptyList,
                  emptyList,
                  emptyList,
                  emptyList,
                  list(
                    new CompiledLlkNodeDefinition(0, 1, emptyList, emptyList),
                    new CompiledLlkNodeDefinition(1, 0, list(0), list(0))
                  ),
                  list(new CompiledLlkEdgeDefinition(0, null, 1))
                );
                const sharedPrefix = new SharedPrefixDefinition(2, 1, terminalLookahead);
                const candidateGroup = new CandidateGroupDefinition(
                  0,
                  list(0, 1),
                  1,
                  terminalLookahead
                );
                const adaptiveGraph = new AdaptiveGraphDefinition(
                  list(
                    new AdaptiveGraphNodeDefinition(
                      AdaptiveKind.__qin_field_MATCH, 2, -1, emptyList,
                      "IdentifierName", null, defaultMode, -1
                    ),
                    new AdaptiveGraphNodeDefinition(
                      AdaptiveKind.__qin_field_MATCH, 3, -1, emptyList,
                      "Class", null, defaultMode, -1
                    ),
                    new AdaptiveGraphNodeDefinition(
                      AdaptiveKind.__qin_field_ACCEPT, -1, -1, emptyList,
                      null, null, defaultMode, 0
                    ),
                    new AdaptiveGraphNodeDefinition(
                      AdaptiveKind.__qin_field_ACCEPT, -1, -1, emptyList,
                      null, null, defaultMode, 1
                    )
                  ),
                  list(0, 1)
                );
                const crossRuleFrontier = new CrossRuleFrontierDefinition(
                  0,
                  0,
                  list(0, 1),
                  list(list(new CrossRuleTokenDefinition(
                    "IdentifierName", null, list("get", "set"), defaultMode
                  ))),
                  list(
                    new ContinuationStart(0, 0, emptyList),
                    new ContinuationStart(1, 1, list(new ContinuationFrame(3, 1)))
                  )
                );
                const branches = list(
                  new BranchDefinition(0, emptyList, true, false),
                  new BranchDefinition(1, emptyList, true, false)
                );

                function finiteProgram() {
                  const owner = new FiniteRuleReferenceDefinition("Rule", "0");
                  const gate = new FiniteGateDefinition(owner, 0, 0, true);
                  const token = new FiniteTokenClassDefinition(
                    "IdentifierName", null, list("get"), defaultMode
                  );
                  const frame = new FiniteFrameDefinition(
                    FrameKind.__qin_field_RULE, owner, -1, -1, null, -1
                  );
                  return new FiniteDecisionProgramDefinition(
                    list(0),
                    list(
                      new FiniteInstructionDefinition(
                        0,
                        FiniteInstructionKind.__qin_field_MATCH,
                        list(new FiniteMatchEdgeDefinition(
                          token, 1, list(0, 1)
                        )),
                        emptyList,
                        -1,
                        -1,
                        null,
                        -1,
                        -1,
                        5
                      ),
                      new FiniteInstructionDefinition(
                        1,
                        FiniteInstructionKind.__qin_field_CALL_PREFIX,
                        emptyList,
                        list(new FiniteCallPrefixDefinition(
                          "Rule", "0", list(0, 1), list(frame), 2
                        )),
                        -1,
                        -1,
                        null,
                        -1,
                        -1,
                        -1
                      ),
                      new FiniteInstructionDefinition(
                        2,
                        FiniteInstructionKind.__qin_field_CALL_PROVIDER,
                        emptyList,
                        emptyList,
                        -1,
                        -1,
                        null,
                        -1,
                        -1,
                        -1
                      ),
                      new FiniteInstructionDefinition(
                        3,
                        FiniteInstructionKind.__qin_field_TEST_GATE,
                        emptyList,
                        emptyList,
                        -1,
                        -1,
                        gate,
                        4,
                        5,
                        -1
                      ),
                      new FiniteInstructionDefinition(
                        4,
                        FiniteInstructionKind.__qin_field_DISPATCH,
                        emptyList,
                        emptyList,
                        -1,
                        1,
                        null,
                        -1,
                        -1,
                        -1
                      ),
                      new FiniteInstructionDefinition(
                        5,
                        FiniteInstructionKind.__qin_field_FAIL,
                        emptyList,
                        emptyList,
                        -1,
                        -1,
                        null,
                        -1,
                        -1,
                        -1
                      )
                    )
                  );
                }

                const metadata: StaticMetadata = new StaticMetadata(
                  list(new DecisionDefinition(
                    0,
                    0,
                    0,
                    DecisionKind.__qin_field_OR,
                    DecisionAvailability.__qin_field_PLANNED,
                    StaticDispatchBlocker.__qin_field_NONE,
                    2,
                    emptyList,
                    -1,
                    list(
                      DynamicCandidateReason.__qin_field_NONE,
                      DynamicCandidateReason.__qin_field_NONE
                    ),
                    branches,
                    lookahead,
                    sharedPrefix,
                    list(candidateGroup),
                    list(crossRuleFrontier),
                    true,
                    adaptiveGraph,
                    finiteProgram()
                  )),
                  list(new AnalysisDefinition(0, -1, true, true, false, false, 1)),
                  list(new AnalysisDefinition(0, 0, true, true, false, false, 1)),
                  list(new InvocationDefinition(0, 0, 0, "Rule", false, false)),
                  new CoverageDefinition(1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0),
                  "focused-vocabulary"
                );

                const decoded: StaticMetadata = SubhutiStaticGrammarPlan.decodeMetadata(
                  SubhutiStaticGrammarPlan.encodeMetadata(metadata)
                );
                const runtimeDecision = new SubhutiStaticGrammarPlan(decoded).decisionPlan(0);
                const decodedDecision: DecisionDefinition = decoded.decisions().get(0);
                const decodedGroup: CandidateGroupDefinition = decodedDecision.candidateGroups().get(0);
                const decodedTerminal = decodedDecision.sharedPrefix().compiledLookahead()
                  .llkNodes().get(1).terminalCandidates();
                const result = new __QinJavaUtilHashMap();
                result.put("branchIndexesSize", decodedGroup.branchIndexes().size());
                result.put("branchIndex0", decodedGroup.branchIndexes().get(0));
                result.put("branchIndex1", decodedGroup.branchIndexes().get(1));
                result.put("terminalCandidate0", decodedTerminal.get(0));
                result.put("sharedPrefixDefault", decodedDecision.sharedPrefix().orderedDefaultBranchIndex());
                result.put("candidateGroupDefault", decodedGroup.orderedDefaultBranchIndex());
                result.put("hasSharedPrefix", runtimeDecision.hasSharedPrefixExecution());
                result.put("hasAdaptiveGraph", runtimeDecision.hasAdaptiveDecisionGraph());
                result.put("hasFiniteProgram", runtimeDecision.hasFiniteDecisionProgram());
                result;
                """, "generated_ts_subhuti_static_metadata_roundtrip");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        requireNumber(map, "branchIndexesSize", 2);
        requireNumber(map, "branchIndex0", 0);
        requireNumber(map, "branchIndex1", 1);
        requireNumber(map, "terminalCandidate0", 0);
        requireNumber(map, "sharedPrefixDefault", 1);
        requireNumber(map, "candidateGroupDefault", 1);
        require(Boolean.TRUE.equals(map.get("hasSharedPrefix")), "decoded runtime has shared-prefix plan: " + map);
        require(Boolean.TRUE.equals(map.get("hasAdaptiveGraph")), "decoded runtime has adaptive graph: " + map);
        require(Boolean.TRUE.equals(map.get("hasFiniteProgram")), "decoded runtime has finite program: " + map);

        System.out.println("QinGeneratedTsSubhutiStaticMetadataRoundTripSmokeTestMain OK "
                + QinObjectJsonEncoder.toJson(map));
    }

    private static void requireNumber(Map<?, ?> map, String key, int expected) {
        Object value = map.get(key);
        if (!(value instanceof Number number) || number.intValue() != expected) {
            throw new IllegalStateException("Expected " + key + "=" + expected + ", got: " + value + " in " + map);
        }
    }

    private static Path findQinRoot() {
        Path search = Path.of("").toAbsolutePath().normalize();
        while (search != null) {
            if (Files.isDirectory(search.resolve("packages").resolve("qin-runtime-core"))
                    && Files.isDirectory(search.resolve("packages").resolve("qin-parser"))
                    && Files.isRegularFile(search.resolve("qin.config.js"))) {
                return search;
            }
            search = search.getParent();
        }
        throw new IllegalStateException("Cannot find Qin repo root");
    }

    private static String jsPath(Path path) {
        return path.toAbsolutePath().normalize().toString().replace('\\', '/');
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
