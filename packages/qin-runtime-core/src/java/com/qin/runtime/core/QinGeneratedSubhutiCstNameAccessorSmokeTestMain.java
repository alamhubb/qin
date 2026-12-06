package com.qin.runtime.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class QinGeneratedSubhutiCstNameAccessorSmokeTestMain {
    private QinGeneratedSubhutiCstNameAccessorSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        if (!Files.isRegularFile(root.resolve("qin.config.js"))) {
            throw new IllegalStateException("Expected generated TS Slime demo qin.config.js at " + root);
        }

        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import { com_subhuti_struct_SubhutiCst as SubhutiCst } from "@qin/generated-qin-parser-ts/com/subhuti/struct/SubhutiCst.ts";
                import { cstNameOf } from "ovs-compiler/src/factory/OvsCstToSlimeAst/cst-utils.ts";

                const cst = SubhutiCst.builder().name("OvsProgram").build();
                const descriptor = Object.getOwnPropertyDescriptor(cst, "name");
                ({
                  getName: cst.getName(),
                  qinFieldName: cst.__qin_field_name,
                  aliasName: cst.name,
                  cstNameOf: cstNameOf(cst),
                  ownKeys: Object.keys(cst),
                  descriptorMarker: descriptor && descriptor.__qin_accessor_descriptor,
                  descriptorValueType: descriptor && typeof descriptor.value,
                  descriptorGetType: descriptor && typeof descriptor.get
                });
                """, "generated_subhuti_cst_name_accessor_smoke");

        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        requireName(map, "getName");
        requireName(map, "qinFieldName");
        requireName(map, "aliasName");
        requireName(map, "cstNameOf");

        System.out.println("QinGeneratedSubhutiCstNameAccessorSmokeTestMain OK " + map);
    }

    private static void requireName(Map<?, ?> map, String key) {
        if (!"OvsProgram".equals(String.valueOf(map.get(key)))) {
            throw new IllegalStateException("Expected " + key + "=OvsProgram, got: " + map);
        }
    }
}
