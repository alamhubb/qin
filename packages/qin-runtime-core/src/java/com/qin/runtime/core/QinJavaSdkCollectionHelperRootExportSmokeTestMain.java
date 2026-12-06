package com.qin.runtime.core;

import java.nio.file.Path;

public final class QinJavaSdkCollectionHelperRootExportSmokeTestMain {
    private QinJavaSdkCollectionHelperRootExportSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import {
                  __qin_collection_size__,
                  __qin_collection_is_empty__,
                  __qin_collection_get__,
                  __qin_collection_contains__,
                  __qin_collection_to_array__
                } from "@qin/java-sdk-js";

                const values = [10, 20, 30];
                [
                  __qin_collection_size__(values),
                  __qin_collection_is_empty__(values),
                  __qin_collection_get__(values, 1),
                  __qin_collection_contains__(values, 30),
                  __qin_collection_to_array__(values).join(",")
                ].join("|");
                """, "java_sdk_collection_helper_root_export");
        if (!"3|false|20.0|true|10.0,20.0,30.0".equals(String.valueOf(result))) {
            throw new IllegalStateException("Unexpected collection helper root export result: " + result);
        }
        System.out.println("QinJavaSdkCollectionHelperRootExportSmokeTestMain OK");
    }
}
