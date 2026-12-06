package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinOvsParserMethodMetadataProbeMain {
    private QinOvsParserMethodMetadataProbeMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import OvsParser from "ovs-compiler/src/parser/OvsParser.ts";

                function methodInfo(value) {
                  if (value === null || value === undefined) return null;
                  const ownDescriptor = Object.getOwnPropertyDescriptor(value, "method");
                  const ownNameDescriptor = Object.getOwnPropertyDescriptor(value, "name");
                  const proto = Object.getPrototypeOf(value);
                  const protoDescriptor = proto ? Object.getOwnPropertyDescriptor(proto, "method") : null;
                  const ownKeys = Object.getOwnPropertyNames(value).slice(0, 20);
                  return {
                    type: typeof value,
                    name: value.name,
                    qinRuleName: value.__qinSubhutiRuleName,
                    isRule: value.__isSubhutiRule__ === true,
                    isWrapped: value.__qinSubhutiRuleWrapped === true,
                    keys: Object.keys(value).slice(0, 20),
                    ownKeys,
                    ownNameDescriptorValueType: ownNameDescriptor ? typeof ownNameDescriptor.value : null,
                    ownNameDescriptorGetType: ownNameDescriptor ? typeof ownNameDescriptor.get : null,
                    ownDescriptorValueType: ownDescriptor ? typeof ownDescriptor.value : null,
                    ownDescriptorGetType: ownDescriptor ? typeof ownDescriptor.get : null,
                    ownDescriptorSetType: ownDescriptor ? typeof ownDescriptor.set : null,
                    protoDescriptorValueType: protoDescriptor ? typeof protoDescriptor.value : null,
                    protoDescriptorGetType: protoDescriptor ? typeof protoDescriptor.get : null,
                    methodType: typeof value.method,
                    methodName: value.method && value.method.name,
                    methodQinRuleName: value.method && value.method.__qinSubhutiRuleName,
                    methodIsRule: value.method && value.method.__isSubhutiRule__ === true,
                    methodIsWrapped: value.method && value.method.__qinSubhutiRuleWrapped === true,
                    methodOwnKeys: value.method ? Object.getOwnPropertyNames(value.method).slice(0, 20) : [],
                    methodOwnNameDescriptorValueType: value.method ? typeof Object.getOwnPropertyDescriptor(value.method, "name")?.value : null,
                    methodOwnNameDescriptorGetType: value.method ? typeof Object.getOwnPropertyDescriptor(value.method, "name")?.get : null,
                    methodKeys: value.method ? Object.keys(value.method).slice(0, 20) : [],
                    sameAsMethod: value.method === value,
                    sameAsNestedMethod: value.method && value.method.method === value.method,
                    nestedOwnDescriptorValueType: value.method ? typeof Object.getOwnPropertyDescriptor(value.method, "method")?.value : null,
                    nestedProtoDescriptorValueType: value.method ? typeof Object.getOwnPropertyDescriptor(Object.getPrototypeOf(value.method), "method")?.value : null,
                    nestedMethodName: value.method && value.method.method && value.method.method.name,
                    nestedMethodQinRuleName: value.method && value.method.method && value.method.method.__qinSubhutiRuleName,
                    nestedMethodOwnKeys: value.method && value.method.method ? Object.getOwnPropertyNames(value.method.method).slice(0, 20) : []
                  };
                }

                const parser = new OvsParser("div { }");
                ({
                  programMethodInfo: methodInfo(parser.OvsProgram),
                  moduleItemMethodInfo: methodInfo(parser.ModuleItem)
                });
                """, "ovs_parser_method_metadata_probe");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> program = (Map<String, Object>) map.get("programMethodInfo");
        @SuppressWarnings("unchecked")
        Map<String, Object> moduleItem = (Map<String, Object>) map.get("moduleItemMethodInfo");
        require(program != null, "Missing program method info: " + map);
        require(moduleItem != null, "Missing module item method info: " + map);
        require("function".equals(program.get("type")), "Program should be a function: " + map);
        require("OvsProgram".equals(program.get("name")), "Program name should be OvsProgram: " + map);
        require("OvsProgram".equals(program.get("qinRuleName")), "Program rule name should be OvsProgram: " + map);
        require(Boolean.TRUE.equals(program.get("isRule")), "Program should be marked as a Subhuti rule: " + map);
        require(Boolean.TRUE.equals(program.get("isWrapped")), "Program should be wrapped: " + map);
        require("OvsProgram".equals(program.get("methodName")), "Program nested method name should be OvsProgram: " + map);
        require("OvsProgram".equals(program.get("methodQinRuleName")),
                "Program nested method rule name should be OvsProgram: " + map);
        require(Boolean.TRUE.equals(program.get("methodIsRule")), "Program nested method should be a Subhuti rule: " + map);
        require(Boolean.TRUE.equals(program.get("methodIsWrapped")), "Program nested method should be wrapped: " + map);
        require(!Boolean.TRUE.equals(program.get("sameAsNestedMethod")),
                "Program nested method should not self-reference: " + map);
        require("function".equals(moduleItem.get("type")), "ModuleItem should be a function: " + map);
        require("ModuleItem".equals(moduleItem.get("name")), "ModuleItem name should be ModuleItem: " + map);
        require("ModuleItem".equals(moduleItem.get("qinRuleName")), "ModuleItem rule name should be ModuleItem: " + map);
        require(Boolean.TRUE.equals(moduleItem.get("isRule")), "ModuleItem should be marked as a Subhuti rule: " + map);
        require(Boolean.TRUE.equals(moduleItem.get("isWrapped")), "ModuleItem should be wrapped: " + map);
        require(!Boolean.TRUE.equals(moduleItem.get("sameAsNestedMethod")),
                "ModuleItem nested method should not self-reference: " + map);
        System.out.println("QinOvsParserMethodMetadataProbeMain OK " + map);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
