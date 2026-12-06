package com.qin.runtime.core;

import java.nio.file.Path;
import java.util.Map;

public final class QinModuleClassForContinueUpdateSmokeTestMain {
    private QinModuleClassForContinueUpdateSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = QinOvsCsstsDemoPaths.generatedTsSlimeDemoRoot();
        Object result = new QinJsPackageRunner().runModuleSource(root, """
                import { __QinJavaUtilArrayList, __qin_collection_get__, __qin_collection_size__ } from "@qin/java-sdk-js";

                class ContinueProbe {
                  run(): string {
                    const children = new __QinJavaUtilArrayList(["import", "named", "from", "source", "semi", "a", "b"]);
                    const body = new __QinJavaUtilArrayList();
                    let trace = "";
                    for (let i: number = 0; i < __qin_collection_size__(children); i++) {
                      trace = trace + String(i);
                      const child = __qin_collection_get__(children, i);
                      if (i == 0) {
                        body.add("import");
                        i = 1;
                        continue;
                      }
                      this.collectOne(child, body);
                    }
                    let visited = "";
                    for (const item of body) {
                      visited = visited + item;
                    }
                    return trace + ":" + visited;
                  }
                  collectOne(child: string, body: __QinJavaUtilArrayList): void {
                    body.add(child);
                  }
                }
                const visited = new ContinueProbe().run();
                ({ visited });
                """, "module_class_for_continue_update_smoke");
        if (!(result instanceof Map<?, ?> map)) {
            throw new IllegalStateException("Expected object result, got: " + result);
        }
        Object visited = map.get("visited");
        if (!"023456:importfromsourcesemiab".equals(visited)) {
            throw new IllegalStateException("Expected Java-list shaped for/continue collection to preserve following items; got: " + QinObjectJsonEncoder.toJson(result));
        }
        System.out.println("QinModuleClassForContinueUpdateSmokeTestMain OK");
    }
}
