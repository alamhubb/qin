package com.qin.runtime.core;

import java.nio.file.Path;

public final class QinGeneratedTsJavaMapUnmodifiableReturnSmokeTestMain {
    private QinGeneratedTsJavaMapUnmodifiableReturnSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import {
                  __QinJavaUtilHashMap,
                  __QinJavaUtilCollections
                } from "@qin/java-sdk-js";

                function orderedSnapshot(source: __QinJavaUtilHashMap): __QinJavaUtilHashMap {
                  return __QinJavaUtilCollections.unmodifiableMap(new __QinJavaUtilHashMap(source));
                }

                class StaticGrammarShape {
                  __qin_field_rules: __QinJavaUtilHashMap | null = null as any;

                  constructor() {
                    const baseRules = new __QinJavaUtilHashMap();
                    baseRules.put("rule", "body");
                    this.__qin_field_rules = StaticGrammarShape.orderedSnapshot(baseRules);
                  }

                  static orderedSnapshot(source: __QinJavaUtilHashMap): __QinJavaUtilHashMap {
                    return __QinJavaUtilCollections.unmodifiableMap(new __QinJavaUtilHashMap(source));
                  }

                  rules(): __QinJavaUtilHashMap {
                    return this.__qin_field_rules;
                  }
                }

                const directSource = new __QinJavaUtilHashMap();
                directSource.put("direct", "ok");
                const directSnapshot = orderedSnapshot(directSource);
                const shape = new StaticGrammarShape();
                const snapshot = shape.rules();
                [
                  directSnapshot.get("direct"),
                  snapshot.size(),
                  snapshot.get("rule")
                ].join("|");
                """, "generated_ts_java_map_unmodifiable_return");
        if (!"ok|1.0|body".equals(String.valueOf(result))) {
            throw new IllegalStateException("Unexpected unmodifiable map return result: " + result);
        }
        System.out.println("QinGeneratedTsJavaMapUnmodifiableReturnSmokeTestMain OK");
    }
}
