package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Focused smoke for calling generated Slime static grammar factory methods
 * through Qin JVM module-class execution.
 */
public final class QinModuleClassSlimeStaticGrammarCallSmokeTestMain {
    private QinModuleClassSlimeStaticGrammarCallSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path parserRoot = Path.of("packages", "qin-language", "generated", "qin-parser-ts")
                .toAbsolutePath()
                .normalize();
        runGeneratedAtomicLongProbe(parserRoot);
        runGeneratedMustConsumeProbe(parserRoot);
        runGeneratedHashMapPutIfAbsentProbe(parserRoot);
        runStaticConstantProbe(parserRoot);
        runFunctionStaticGrammarProbe(parserRoot);
        runDirectRuleNameProbe(parserRoot);
        runGeneratedEnumSwitchProbe(parserRoot);
        runAssignedRuleNameProbe(parserRoot);
        runOrderedSnapshotValuesProbe(parserRoot);
        runDirectBuilderTwoRuleProbe(parserRoot);
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-slime-static-grammar-call-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_slime_parser_identifier_SlimeIdentifierStaticGrammar as SlimeIdentifierStaticGrammar } from "../../../com/slime/parser/identifier/SlimeIdentifierStaticGrammar.ts";

                const grammar = SlimeIdentifierStaticGrammar.grammar();
                grammar;
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSlimeStaticGrammarCallSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (result == null) {
            throw new IllegalStateException("Expected SlimeIdentifierStaticGrammar.grammar() result");
        }
        System.out.println("QinModuleClassSlimeStaticGrammarCallSmokeTestMain OK");
    }

    private static void runGeneratedAtomicLongProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-atomic-long-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { __QinJavaUtilConcurrentAtomicLong, __QinJavaUtilConcurrentAtomicLong as AtomicLong } from "@qin/java-sdk-js";

                const counter = new AtomicLong(2);
                counter.incrementAndGet();
                counter.set(10);
                counter.get();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassAtomicLongSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        double value = Double.parseDouble(String.valueOf(result));
        if (value != 10.0d) {
            throw new IllegalStateException("Expected generated AtomicLong facade result, got: " + result);
        }
    }

    private static void runGeneratedMustConsumeProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-generated-must-consume-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar } from "../../../com/subhuti/parser/SubhutiStaticGrammar.ts";

                SubhutiStaticGrammar.mustConsume(SubhutiStaticGrammar.consume("IdentifierName"));
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiGeneratedMustConsumeSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!Boolean.TRUE.equals(result)) {
            throw new IllegalStateException("Expected generated mustConsume(CONSUME) to be true, got: " + result);
        }
    }

    private static void runStaticConstantProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-slime-static-grammar-static-constant-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_slime_parser_identifier_SlimeIdentifierStaticGrammar as SlimeIdentifierStaticGrammar } from "../../../com/slime/parser/identifier/SlimeIdentifierStaticGrammar.ts";

                SlimeIdentifierStaticGrammar.__qin_field_GATE_CAN_START_IDENTIFIER;
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSlimeStaticGrammarStaticConstantSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"SlimeIdentifier.canStartIdentifier".equals(result)) {
            throw new IllegalStateException("Expected initialized Slime static gate constant, got: " + result);
        }
    }

    private static void runFunctionStaticGrammarProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-slime-function-static-grammar-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_slime_parser_function_SlimeFunctionStaticGrammar as SlimeFunctionStaticGrammar } from "../../../com/slime/parser/function/SlimeFunctionStaticGrammar.ts";

                const grammar = SlimeFunctionStaticGrammar.grammar();
                grammar.rule("FormalParameterList").name();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSlimeFunctionStaticGrammarSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"FormalParameterList".equals(result)) {
            throw new IllegalStateException("Expected SlimeFunctionStaticGrammar FormalParameterList rule, got: " + result);
        }
    }

    private static void runDirectRuleNameProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-direct-rule-name-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar } from "../../../com/subhuti/parser/SubhutiStaticGrammar.ts";

                const rule = SubhutiStaticGrammar.rule("DirectRule", SubhutiStaticGrammar.consume("IdentifierName"));
                rule.name();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiDirectRuleNameSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"DirectRule".equals(result)) {
            throw new IllegalStateException("Expected direct RuleDef.name() to preserve name, got: " + result);
        }
    }

    private static void runGeneratedEnumSwitchProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-generated-enum-switch-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import {
                  com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar,
                  com_subhuti_parser_SubhutiStaticGrammar$NodeKind as NodeKind
                } from "../../../com/subhuti/parser/SubhutiStaticGrammar.ts";
                import { __qin_binary__ } from "@qin/java-sdk-js";

                const node = SubhutiStaticGrammar.consume("IdentifierName");
                const hostBinary = globalThis.__qin_binary__;
                if (typeof hostBinary !== "function") {
                  throw new Error("host binary not visible on globalThis: " + typeof hostBinary);
                }
                if (hostBinary("===", node.kind(), NodeKind.__qin_field_CONSUME) !== true) {
                  throw new Error("host enum equality failed before imported helper");
                }
                if (__qin_binary__("===", node.kind(), NodeKind.__qin_field_CONSUME) !== true) {
                  throw new Error(
                    "strict enum equality failed before switch: left="
                    + node.kind().__qinEnumName
                    + "/"
                    + node.kind().__qinEnumOrdinal
                    + ", right="
                    + NodeKind.__qin_field_CONSUME.__qinEnumName
                    + "/"
                    + NodeKind.__qin_field_CONSUME.__qinEnumOrdinal
                    + ", leftClass="
                    + node.kind().getClass().getName()
                    + ", rightClass="
                    + NodeKind.__qin_field_CONSUME.getClass().getName()
                  );
                }
                class EnumSwitchProbe {
                  check(value: any): string {
                    let result = "miss";
                    switch (value) {
                      case NodeKind.__qin_field_CONSUME:
                        result = "consume";
                        break;
                      default:
                        result = "default";
                    }
                    return result;
                  }
                }
                new EnumSwitchProbe().check(node.kind());
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiGeneratedEnumSwitchSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"consume".equals(result)) {
            throw new IllegalStateException("Expected generated enum switch to match CONSUME, got: " + result);
        }
    }

    private static void runDirectBuilderTwoRuleProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-direct-builder-two-rule-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar } from "../../../com/subhuti/parser/SubhutiStaticGrammar.ts";

                const grammar = SubhutiStaticGrammar.builder()
                  .declareAction("first.action")
                  .declareAction("second.action")
                  .rule(SubhutiStaticGrammar.rule("FirstRule", SubhutiStaticGrammar.action("first.action")))
                  .rule(SubhutiStaticGrammar.rule("SecondRule", SubhutiStaticGrammar.action("second.action")))
                  .build();
                grammar.rule("FirstRule").name();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiDirectBuilderTwoRuleSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"FirstRule".equals(result)) {
            throw new IllegalStateException("Expected builder to preserve first RuleDef.name(), got: " + result);
        }
    }

    private static void runGeneratedHashMapPutIfAbsentProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-generated-hash-map-put-if-absent-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import {
                  __QinJavaUtilHashMap,
                  __QinJavaUtilUnmodifiableMap,
                  __QinJavaUtilCollections,
                  __qin_java_hash_key_equals__
                } from "@qin/java-sdk-js";

                const map = new __QinJavaUtilHashMap();
                if (__qin_java_hash_key_equals__("FirstRule", "FirstRule") !== true) {
                  throw new Error("same key equality failed");
                }
                if (__qin_java_hash_key_equals__("FirstRule", "SecondRule") !== false) {
                  throw new Error("different key equality failed");
                }
                if (map.putIfAbsent("FirstRule", "first") != null) {
                  throw new Error("first putIfAbsent should return null");
                }
                if (map.putIfAbsent("SecondRule", "second") != null) {
                  throw new Error("second putIfAbsent should return null");
                }
                if (map.get("FirstRule") !== "first") {
                  throw new Error("FirstRule value mismatch");
                }
                if (map.get("SecondRule") !== "second") {
                  throw new Error("SecondRule value mismatch");
                }
                if (map.entrySet().size() !== 2) {
                  throw new Error("entrySet size mismatch: " + map.entrySet().size());
                }
                let entryCount = 0;
                for (const entry of map.entrySet()) {
                  entryCount++;
                  if (entry.getKey() == null || entry.getValue() == null) {
                    throw new Error("entrySet iteration produced null key/value");
                  }
                }
                if (entryCount !== 2) {
                  throw new Error("entrySet iteration count mismatch: " + entryCount);
                }
                const entriesLikeConstructor = typeof map.entrySet === "function"
                  ? map.entrySet()
                  : map;
                let constructorEntryCount = 0;
                const manualCopy = new __QinJavaUtilHashMap();
                for (const entry of entriesLikeConstructor) {
                  constructorEntryCount++;
                  const key = typeof entry.getKey === "function" ? entry.getKey() : entry[0];
                  const value = typeof entry.getValue === "function" ? entry.getValue() : entry[1];
                  manualCopy.put(key, value);
                }
                if (constructorEntryCount !== 2) {
                  throw new Error("constructor-like entry count mismatch: " + constructorEntryCount);
                }
                if (manualCopy.size() !== 2) {
                  throw new Error("manual constructor-like copy size mismatch: " + manualCopy.size());
                }
                const copied = new __QinJavaUtilHashMap(map);
                if (copied.size() !== 2) {
                  throw new Error("copied HashMap size mismatch: " + copied.size());
                }
                if (copied.get("FirstRule") !== "first") {
                  throw new Error("copied FirstRule value mismatch");
                }
                const directUnmodifiable = new __QinJavaUtilUnmodifiableMap(copied);
                if (directUnmodifiable.get("FirstRule") !== "first") {
                  throw new Error("direct unmodifiable FirstRule value mismatch");
                }
                const collectionUnmodifiable = __QinJavaUtilCollections.unmodifiableMap(copied);
                if (collectionUnmodifiable.get("FirstRule") !== "first") {
                  throw new Error("collections unmodifiable FirstRule value mismatch");
                }
                "ok";
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassGeneratedHashMapPutIfAbsentSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"ok".equals(result)) {
            throw new IllegalStateException("Expected generated HashMap putIfAbsent semantics, got: " + result);
        }
    }

    private static void runOrderedSnapshotValuesProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-ordered-snapshot-values-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar } from "../../../com/subhuti/parser/SubhutiStaticGrammar.ts";
                import { __QinJavaUtilHashMap } from "@qin/java-sdk-js";

                const first = SubhutiStaticGrammar.rule("FirstRule", SubhutiStaticGrammar.action("first.action"));
                const second = SubhutiStaticGrammar.rule("SecondRule", SubhutiStaticGrammar.action("second.action"));
                const base = new __QinJavaUtilHashMap();
                base.putIfAbsent(first.name(), first);
                base.putIfAbsent(second.name(), second);
                if (base.get("FirstRule") == null) {
                  throw new Error("base direct get returned null");
                }
                const firstEntry = base.entrySet().get(0);
                if (firstEntry == null) {
                  throw new Error("base entrySet[0] returned null");
                }
                if (firstEntry.getKey() == null) {
                  throw new Error("base entrySet[0].getKey returned null");
                }
                if (firstEntry.getValue() == null) {
                  throw new Error("base entrySet[0].getValue returned null");
                }
                const copied = new __QinJavaUtilHashMap(base);
                if (copied.size() !== 2) {
                  throw new Error("copied HashMap size was " + copied.size());
                }
                if (copied.get("FirstRule") == null) {
                  throw new Error("copied HashMap direct get returned null");
                }
                const snapshot = SubhutiStaticGrammar.orderedSnapshot(base);
                const direct = snapshot.get("FirstRule");
                if (direct == null) {
                  throw new Error("orderedSnapshot direct get returned null");
                }
                const values = snapshot.values();
                const firstValue = values.get(0);
                if (firstValue == null) {
                  throw new Error("orderedSnapshot values[0] returned null");
                }
                firstValue.name();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiOrderedSnapshotValuesSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"FirstRule".equals(result)) {
            throw new IllegalStateException("Expected orderedSnapshot values to preserve first RuleDef, got: " + result);
        }
    }

    private static void runAssignedRuleNameProbe(Path parserRoot) throws Exception {
        Path probeDir = parserRoot
                .resolve(".qin")
                .resolve("module-class-subhuti-assigned-rule-name-smoke")
                .resolve(String.valueOf(System.nanoTime()));
        Files.createDirectories(probeDir);
        Path entry = probeDir.resolve("probe.ts");
        Files.writeString(entry, """
                import { com_subhuti_parser_SubhutiStaticGrammar as SubhutiStaticGrammar } from "../../../com/subhuti/parser/SubhutiStaticGrammar.ts";

                const rule = SubhutiStaticGrammar.rule("AssignedRule", SubhutiStaticGrammar.action("assigned.action"));
                rule.withAssignedOccurrences().name();
                """, StandardCharsets.UTF_8);

        Object result = new QinInMemoryJvmRunner().compileAndRunModuleClasses(
                entry,
                parserRoot,
                "probe.QinModuleClassSubhutiAssignedRuleNameSmoke",
                "",
                probeDir.resolve(".qin").resolve("module-class-cache"),
                "");
        if (!"AssignedRule".equals(result)) {
            throw new IllegalStateException("Expected assigned RuleDef.name() to preserve name, got: " + result);
        }
    }
}
