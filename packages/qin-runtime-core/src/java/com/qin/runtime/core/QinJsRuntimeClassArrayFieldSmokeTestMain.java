package com.qin.runtime.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinJsRuntimeClassArrayFieldSmokeTestMain {
    private QinJsRuntimeClassArrayFieldSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-js-runtime-class-array-field-");
        Files.writeString(root.resolve("qin.config.js"),
                "export default { name: \"qin-js-runtime-class-array-field\" };\n",
                StandardCharsets.UTF_8);
        Object result = new QinJsPackageRunner().runModuleSource(
                root,
                """
                class Probe {
                  constructor() {
                    this.__items = Array.from("");
                  }
                  values() {
                    return this.__items;
                  }
                  add(value) {
                    const items = this.values();
                    items.push(value);
                  }
                  size() {
                    const items = this.values();
                    return items.length;
                  }
                  first() {
                    const items = this.values();
                    return items[0];
                  }
                }
                const probe = new Probe();
                probe.add("ok");
                probe.first() + ":" + probe.size();
                """,
                "js_runtime_class_array_field");
        if (!"ok:1".equals(result)) {
            throw new IllegalStateException("Expected class array field result ok:1, got: " + result);
        }
        System.out.println("QinJsRuntimeClassArrayFieldSmokeTestMain OK");
    }
}
