package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinOvsParserCstNameProbeMain {
    private QinOvsParserCstNameProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import OvsParser from "ovs-compiler/src/parser/OvsParser.ts";
                import { normalizeGeneratedCst } from "cssts-compiler";
                import { cstChildrenOf, cstNameOf } from "ovs-compiler/src/factory/OvsCstToSlimeAst/cst-utils.ts";

                const source = 'div(class = "stable-wrapper") { "probe-marker" }';
                const parser = new OvsParser(source);
                const first = parser.LA(1);
                const parsedCst = parser.OvsProgram();
                const normalizedCst = normalizeGeneratedCst(parsedCst);
                const parsedDescriptor = Object.getOwnPropertyDescriptor(parsedCst, "name");
                const normalizedDescriptor = Object.getOwnPropertyDescriptor(normalizedCst, "name");
                const parsedGetNameDescriptor = Object.getOwnPropertyDescriptor(parsedCst, "getName");
                const normalizedGetNameDescriptor = Object.getOwnPropertyDescriptor(normalizedCst, "getName");
                const parsedFieldDescriptor = Object.getOwnPropertyDescriptor(parsedCst, "__qin_field_name");
                const normalizedFieldDescriptor = Object.getOwnPropertyDescriptor(normalizedCst, "__qin_field_name");
                const parsedTokenDescriptor = Object.getOwnPropertyDescriptor(first, "__qin_field_tokenName");

                ({
                  parsedGetNameType: typeof parsedCst.getName,
                  parsedGetName: parsedCst.getName(),
                  parsedFieldName: parsedCst.__qin_field_name,
                  parsedTokenName: typeof first.getTokenName === "function" ? first.getTokenName() : null,
                  parsedTokenFieldName: first.__qin_field_tokenName,
                  parsedAliasName: parsedCst.name,
                  parsedHelperName: cstNameOf(parsedCst),
                  parsedChildrenLength: cstChildrenOf(parsedCst).length,
                  parsedFirstChildName: cstChildrenOf(parsedCst).length > 0 ? cstNameOf(cstChildrenOf(parsedCst)[0]) : null,
                  parsedDescriptorMarker: parsedDescriptor && parsedDescriptor.__qin_accessor_descriptor,
                  parsedDescriptorGetType: parsedDescriptor && typeof parsedDescriptor.get,
                  parsedGetNameDescriptorType: parsedGetNameDescriptor && typeof parsedGetNameDescriptor.value,
                  parsedFieldDescriptorGetType: parsedFieldDescriptor && typeof parsedFieldDescriptor.get,
                  parsedFieldDescriptorValueType: parsedFieldDescriptor && typeof parsedFieldDescriptor.value,
                  parsedFieldDescriptorGetterResult: parsedFieldDescriptor && parsedFieldDescriptor.get ? parsedFieldDescriptor.get() : null,
                  parsedTokenDescriptorGetType: parsedTokenDescriptor && typeof parsedTokenDescriptor.get,
                  parsedTokenDescriptorValueType: parsedTokenDescriptor && typeof parsedTokenDescriptor.value,
                  parsedTokenDescriptorGetterResult: parsedTokenDescriptor && parsedTokenDescriptor.get ? parsedTokenDescriptor.get() : null,
                  normalizedGetName: normalizedCst.getName(),
                  normalizedFieldName: normalizedCst.__qin_field_name,
                  normalizedTokenName: typeof normalizedCst.getTokenName === "function" ? normalizedCst.getTokenName() : null,
                  normalizedTokenFieldName: normalizedCst.__qin_field_tokenName,
                  normalizedAliasName: normalizedCst.name,
                  normalizedHelperName: cstNameOf(normalizedCst),
                  normalizedChildrenLength: cstChildrenOf(normalizedCst).length,
                  normalizedFirstChildName: cstChildrenOf(normalizedCst).length > 0 ? cstNameOf(cstChildrenOf(normalizedCst)[0]) : null,
                  normalizedDescriptorMarker: normalizedDescriptor && normalizedDescriptor.__qin_accessor_descriptor,
                  normalizedDescriptorGetType: normalizedDescriptor && typeof normalizedDescriptor.get,
                  normalizedGetNameDescriptorType: normalizedGetNameDescriptor && typeof normalizedGetNameDescriptor.value,
                  normalizedFieldDescriptorGetType: normalizedFieldDescriptor && typeof normalizedFieldDescriptor.get,
                  normalizedFieldDescriptorValueType: normalizedFieldDescriptor && typeof normalizedFieldDescriptor.value,
                  normalizedFieldDescriptorGetterResult: normalizedFieldDescriptor && normalizedFieldDescriptor.get ? normalizedFieldDescriptor.get() : null
                });
                """, "ovs_parser_cst_name_probe");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        requireName(map, "parsedGetName", "OvsProgram");
        requireName(map, "parsedFieldName", "OvsProgram");
        requireName(map, "parsedAliasName", "OvsProgram");
        requireName(map, "parsedHelperName", "OvsProgram");
        requireName(map, "normalizedGetName", "OvsProgram");
        requireName(map, "normalizedFieldName", "OvsProgram");
        requireName(map, "normalizedAliasName", "OvsProgram");
        requireName(map, "normalizedHelperName", "OvsProgram");
        requireName(map, "parsedFirstChildName", "ModuleItem");
        requireName(map, "normalizedFirstChildName", "ModuleItem");

        System.out.println("QinOvsParserCstNameProbeMain OK " + map);
    }

    private static void requireName(Map<?, ?> map, String key, String expected) {
        String actual = String.valueOf(map.get(key));
        if (!expected.equals(actual)) {
            throw new IllegalStateException("Expected " + key + "=" + expected + ", got: " + map);
        }
    }
}
