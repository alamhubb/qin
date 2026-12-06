package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinGeneratedTsSlimeSubclassAssignmentDispatchSmokeTestMain {
    private QinGeneratedTsSlimeSubclassAssignmentDispatchSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import { com_slime_parser_SlimeParser as SlimeParser } from "@qin/generated-qin-parser-ts/com/slime/parser/SlimeParser.ts";
                import {
                  com_slime_parser_base_SlimeJavascriptParserBase$ExpressionParams as ExpressionParams
                } from "@qin/generated-qin-parser-ts/com/slime/parser/base/SlimeJavascriptParserBase.ts";

                class ProbeParser extends SlimeParser {
                  constructor(source) {
                    super(source);
                  }
                }

                function runAssignment(source) {
                  const parser = new ProbeParser(source);
                  let error = null;
                  try {
                    parser.AssignmentExpression(new ExpressionParams(true, false, true));
                  } catch (e) {
                    error = String(e && e.message ? e.message : e);
                  }
                  return {
                    next: parser.LA(1) == null ? "EOF" : parser.LA(1).getTokenName(),
                    error
                  };
                }

                ({ assignment: runAssignment("this") });
                """, "generated_ts_slime_subclass_assignment_dispatch");
        if (!(result instanceof Map<?, ?> rootMap)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        Object assignment = rootMap.get("assignment");
        if (!(assignment instanceof Map<?, ?> probe)) {
            throw new IllegalStateException("Expected assignment probe object, got: " + assignment);
        }
        if (!"EOF".equals(probe.get("next")) || probe.get("error") != null) {
            throw new IllegalStateException("Expected subclass AssignmentExpression EOF without error: "
                    + QinObjectJsonEncoder.toJson(probe));
        }
        System.out.println("QinGeneratedTsSlimeSubclassAssignmentDispatchSmokeTestMain OK");
    }
}
