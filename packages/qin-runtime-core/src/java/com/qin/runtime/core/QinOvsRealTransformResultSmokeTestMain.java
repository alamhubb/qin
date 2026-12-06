package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmGlobal;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinOvsRealTransformResultSmokeTestMain {
    private static final Object INPUT_LOCK = new Object();
    private static final String SOURCE_GLOBAL = "__qin_ovs_real_transform_smoke_source";
    private static final String MARKER_GLOBAL = "__qin_ovs_real_transform_smoke_marker";

    private QinOvsRealTransformResultSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        String marker = "real-transform-marker-" + System.nanoTime();
        String source = """
                div(class = "stable-wrapper") {
                  "%s"
                }
                """.formatted(marker);

        Object result;
        synchronized (INPUT_LOCK) {
            JavaEsmGlobal.__qin_bind_global__(SOURCE_GLOBAL, source);
            JavaEsmGlobal.__qin_bind_global__(MARKER_GLOBAL, marker);
            result = new QinJsPackageRunner().runModuleSource(root, """
                import { ovsTransformFile, vitePluginOvsTransform } from "ovs-compiler";
                import OvsParser from "ovs-compiler/src/parser/OvsParser.ts";
                import { normalizeGeneratedCst } from "cssts-compiler";
                import { OvsCstToSlimeAst } from "ovs-compiler/src/factory/OvsCstToSlimeAst/OvsCstToSlimeAst.ts";
                import { cstChildrenOf, cstNameOf } from "ovs-compiler/src/factory/OvsCstToSlimeAst/cst-utils.ts";

                const source = globalThis.__qin_ovs_real_transform_smoke_source;
                const marker = globalThis.__qin_ovs_real_transform_smoke_marker;
                const parser = new OvsParser(source);
                const parserPrototype = Object.getPrototypeOf(parser);
                const programMethod = parser.OvsProgram;
                const moduleItemMethod = parser.ModuleItem;
                const programDescriptor = Object.getOwnPropertyDescriptor(parserPrototype, "OvsProgram");
                const moduleItemDescriptor = Object.getOwnPropertyDescriptor(parserPrototype, "ModuleItem");
                const first = parser.LA(1);
                const second = parser.LA(2);
                const third = parser.LA(3);
                const fourth = parser.LA(4);
                const fifth = parser.LA(5);
                const sixth = parser.LA(6);
                const seventh = parser.LA(7);
                const parsedCst = parser.OvsProgram();
                const normalizedCst = normalizeGeneratedCst(parsedCst);
                const directUtil = new OvsCstToSlimeAst();
                const directProgramAst = directUtil.toOvsProgram(normalizedCst);
                const directAst = directUtil.toOvsFileAst(normalizedCst);
                function astField(node, name) {
                  if (node === null || node === undefined) return null;
                  const qinField = node["__qin_field_" + name];
                  if (qinField !== null && qinField !== undefined && typeof qinField !== "function") return qinField;
                  const direct = node[name];
                  if (direct !== null && direct !== undefined && typeof direct !== "function") return direct;
                  if (typeof direct === "function") return direct.call(node);
                  const suffix = name.slice(0, 1).toUpperCase() + name.slice(1);
                  const getter = node["get" + suffix];
                  if (typeof getter === "function") return getter.call(node);
                  return null;
                }

                const directProgramBody = directProgramAst ? astField(directProgramAst, "body") : [];
                const directBody = directAst ? astField(directAst, "body") : [];
                const fileTransformed = ovsTransformFile(source);
                const fileAst = fileTransformed.ast;
                const fileBody = fileAst ? astField(fileAst, "body") : [];
                const transformed = vitePluginOvsTransform(source);
                const code = transformed.code;

                function tokenInfo(token) {
                  if (token === null || token === undefined) return null;
                  return {
                    name: token.getTokenName(),
                    value: token.getTokenValue(),
                    lineBreakBefore: token.hasLineBreakBefore()
                  };
                }

                function nodeType(node) {
                  if (node === null || node === undefined) return null;
                  const type = astField(node, "type");
                  if (typeof type === "string") return type;
                  if (type !== null && type !== undefined && typeof type.name === "function") return type.name();
                  return null;
                }

                function expressionType(node) {
                  if (node === null || node === undefined) return null;
                  const expression = astField(node, "expression");
                  if (expression === null || expression === undefined) return null;
                  return nodeType(expression);
                }

                function cstName(node) {
                  if (node === null || node === undefined) return null;
                  if (typeof node.getName === "function") return node.getName();
                  return node.name;
                }

                function cstChildren(node) {
                  if (node === null || node === undefined) return [];
                  if (node.children !== null && node.children !== undefined && typeof node.children !== "function") return node.children;
                  if (typeof node.getChildren === "function") return node.getChildren();
                  return [];
                }

                function firstChild(node) {
                  const children = cstChildren(node);
                  return children.length > 0 ? children[0] : null;
                }

                function functionInfo(value) {
                  if (value === null || value === undefined) return null;
                  return {
                    type: typeof value,
                    name: value.name,
                    qinRuleName: value.__qinSubhutiRuleName,
                    isRule: value.__isSubhutiRule__ === true,
                    isWrapped: value.__qinSubhutiRuleWrapped === true,
                    keys: Object.keys(value).slice(0, 20)
                  };
                }

                function descriptorInfo(value) {
                  if (value === null || value === undefined) return null;
                  return {
                    type: typeof value,
                    keys: Object.keys(value).slice(0, 20),
                    valueInfo: functionInfo(value.value),
                    getType: typeof value.get,
                    marker: value.__qin_accessor_descriptor
                  };
                }

                const normalizedChild0 = firstChild(normalizedCst);
                const normalizedChild1 = firstChild(normalizedChild0);
                const normalizedChild2 = firstChild(normalizedChild1);
                const normalizedChild3 = firstChild(normalizedChild2);
                const normalizedChild4 = firstChild(normalizedChild3);
                const helperChild0 = cstChildrenOf(normalizedCst)[0];
                const helperChild1 = cstChildrenOf(helperChild0)[0];
                const helperChild2 = cstChildrenOf(helperChild1)[0];
                const helperChild3 = cstChildrenOf(helperChild2)[0];
                const helperChild4 = cstChildrenOf(helperChild3)[0];
                const directRenderCst = normalizedChild3 && cstName(normalizedChild3) === "OvsRenderStatement"
                  ? normalizedChild3
                  : normalizedChild4;
                const helperDirectRenderCst = helperChild3 && cstNameOf(helperChild3) === "OvsRenderStatement"
                  ? helperChild3
                  : helperChild4;
                const rootKeys = Object.keys(normalizedCst).slice(0, 20);
                const rootNameField = normalizedCst.name;
                const rootChildrenField = normalizedCst.children;
                const rootGetNameField = normalizedCst.getName;
                const directBody0 = directBody.length > 0 ? directBody[0] : null;
                const directBody0Expression = directBody0 ? astField(directBody0, "expression") : null;

                ({
                  la1: tokenInfo(first),
                  la2: tokenInfo(second),
                  la3: tokenInfo(third),
                  la4: tokenInfo(fourth),
                  la5: tokenInfo(fifth),
                  la6: tokenInfo(sixth),
                  la7: tokenInfo(seventh),
                  programMethodInfo: functionInfo(programMethod),
                  moduleItemMethodInfo: functionInfo(moduleItemMethod),
                  programDescriptorInfo: descriptorInfo(programDescriptor),
                  moduleItemDescriptorInfo: descriptorInfo(moduleItemDescriptor),
                  cstRootName: parsedCst.getName(),
                  normalizedPath0: cstName(normalizedCst),
                  normalizedPath1: cstName(normalizedChild0),
                  normalizedPath2: cstName(normalizedChild1),
                  normalizedPath3: cstName(normalizedChild2),
                  normalizedPath4: cstName(normalizedChild3),
                  rootKeys,
                  rootNameType: typeof rootNameField,
                  rootNameValue: String(rootNameField),
                  rootChildrenType: typeof rootChildrenField,
                  rootGetNameType: typeof rootGetNameField,
                  rootGetNameValue: typeof rootGetNameField === "function" ? String(rootGetNameField.call(normalizedCst)) : null,
                  rootNameDescriptorMarker: rootNameField && rootNameField.__qin_accessor_descriptor,
                  rootNameDescriptorGetType: rootNameField && typeof rootNameField.get,
                  rootGetNameDescriptorMarker: rootGetNameField && rootGetNameField.__qin_accessor_descriptor,
                  rootGetNameDescriptorGetType: rootGetNameField && typeof rootGetNameField.get,
                  rootQinFieldNameType: typeof normalizedCst.__qin_field_name,
                  rootQinFieldNameValue: String(normalizedCst.__qin_field_name),
                  rootQinFieldChildrenType: typeof normalizedCst.__qin_field_children,
                  helperRootName: cstNameOf(normalizedCst),
                  helperRootChildrenLength: cstChildrenOf(normalizedCst).length,
                  helperRootChild0Name: cstChildrenOf(normalizedCst).length > 0 ? cstNameOf(cstChildrenOf(normalizedCst)[0]) : null,
                  helperPath1: cstNameOf(helperChild0),
                  helperPath2: cstNameOf(helperChild1),
                  helperPath3: cstNameOf(helperChild2),
                  helperPath4: cstNameOf(helperChild3),
                  helperPath5: cstNameOf(helperChild4),
                  helperChild1ChildrenLength: cstChildrenOf(helperChild1).length,
                  helperChild2ChildrenLength: cstChildrenOf(helperChild2).length,
                  helperChild3ChildrenLength: cstChildrenOf(helperChild3).length,
                  directAstType: nodeType(directAst),
                  directProgramAstType: nodeType(directProgramAst),
                  directProgramBodyLength: directProgramBody.length,
                  directProgramBody0Type: directProgramBody.length > 0 ? nodeType(directProgramBody[0]) : null,
                  directProgramBody0ExpressionType: directProgramBody.length > 0 ? expressionType(directProgramBody[0]) : null,
                  directBodyLength: directBody.length,
                  directBody0Type: directBody.length > 0 ? nodeType(directBody[0]) : null,
                  directBody0ExpressionType: directBody.length > 0 ? expressionType(directBody[0]) : null,
                  directBody0Keys: directBody0 ? Object.keys(directBody0).slice(0, 20) : [],
                  directBody0ExpressionKeys: directBody0Expression ? Object.keys(directBody0Expression).slice(0, 20) : [],
                  directBody0ExpressionRawType: directBody0Expression ? astField(directBody0Expression, "type") : null,
                  directRenderCstName: cstName(directRenderCst),
                  helperDirectRenderCstName: cstNameOf(helperDirectRenderCst),
                  cstTreePreview: parsedCst.toTreeString().slice(0, 700),
                  canStartOvsRenderShape:
                    first.getTokenName() === "IdentifierName" &&
                    second.getTokenName() === "LParen",
                  fileAstType: nodeType(fileAst),
                  fileBodyLength: fileBody.length,
                  fileBody0Type: fileBody.length > 0 ? nodeType(fileBody[0]) : null,
                  fileBody0ExpressionType: fileBody.length > 0 ? expressionType(fileBody[0]) : null,
                  fileBody1Type: fileBody.length > 1 ? nodeType(fileBody[1]) : null,
                  fileBody1ExpressionType: fileBody.length > 1 ? expressionType(fileBody[1]) : null,
                  codeLength: code.length,
                  containsMarker: code.includes(marker),
                  containsDefineOvsComponent: code.includes("defineOvsComponent"),
                  codePreview: code.slice(0, 240)
                });
                """, "ovs_real_transform_result_smoke");
        }

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        Object codeLength = map.get("codeLength");
        if (!(codeLength instanceof Number length)
                || length.intValue() <= 0
                || !Boolean.TRUE.equals(map.get("containsMarker"))
                || !Boolean.TRUE.equals(map.get("containsDefineOvsComponent"))) {
            throw new IllegalStateException("Expected non-empty standard OVS transform output, got: "
                    + QinObjectJsonEncoder.toJson(map, 12000));
        }

        System.out.println("QinOvsRealTransformResultSmokeTestMain OK " + QinObjectJsonEncoder.toJson(map, 12000));
    }
}
