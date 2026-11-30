package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinGenericMapFieldSmokeTestMain {
    public static void main(String[] args) throws Exception {
        String source = """
                import { TreeMap, TreeSet, SortedMap } from "java:java.util";
                class Item { name: string; constructor() { this.name = "item"; } }
                class Items {
                    rows: TreeMap<string, Item>;
                    constructor() { this.rows = new TreeMap(); this.rows.put("key", new Item()); }
                    read(): string { return this.rows.get("key").name; }
                    parameter(rows: SortedMap<string, Item>): string { return rows.get("key").name; }
                    sorted(): string {
                        const sorted: TreeSet<string> = new TreeSet();
                        sorted.add("set");
                        return sorted.iterator().next();
                    }
                    all(): string { return this.read() + "/" + this.parameter(this.rows) + "/" + this.sorted(); }
                }
                export const result = new Items().all();
                """;
        var program = new QinFrontendLowerer().lowerSource(source);
        var items = program.classDeclarations().stream().filter(value -> value.simpleName().equals("Items")).findFirst().orElseThrow();
        var fieldType = items.fields().get(0).type();
        if (!"java.util.TreeMap".equals(fieldType.binaryName()) || fieldType.typeArguments().size() != 2) {
            throw new AssertionError("Lost sorted map declaration " + fieldType);
        }
        Path root = Files.createTempDirectory("qin-generic-map-field-");
        Path entry = root.resolve("entry.qin");
        Files.writeString(entry, source, StandardCharsets.UTF_8);
        Object result = new QinInMemoryJvmRunner(new QinSlimeCfaCompiler())
                .compileAndRunModuleClasses(entry, root, "probe.QinGenericMapField", "generic-map-field-v1");
        if (!"item/item/set".equals(String.valueOf(result))) throw new AssertionError("Unexpected map field " + result);
        System.out.println("QinGenericMapFieldSmokeTestMain OK");
    }
}
