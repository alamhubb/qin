package com.qin.lang.module.resolver;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proves a regex literal cannot hide a later default export from module linking.
 */
public final class QinLinkedModuleDefaultExportRegexSmokeTestMain {
    private QinLinkedModuleDefaultExportRegexSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-linked-default-regex-");
        Path entry = root.resolve("plugin.mjs");
        Files.writeString(entry, """
                function parseTemplateAttrs(raw) {
                  const pattern = /([^\\s=]+)(?:\\s*=\\s*("[^"]*"|'[^']*'|[^\\s"']+))?/g;
                  return pattern.exec(raw || "");
                }
                function vuePlugin() {
                  return parseTemplateAttrs("ok");
                }
                export default vuePlugin;
                """, StandardCharsets.UTF_8);

        QinModuleGraph graph = new QinModuleGraphBuilder().build(entry);
        QinLinkedModuleSource linked = new QinLinkedModuleSourceEmitter().emit(graph);
        String section = linked.moduleSections().get(0).classSource();
        require(!section.contains("export default vuePlugin"), "default export was rewritten");
        require(section.contains("__qin_export_init__"), "default export slot initializer missing");
        require(section.contains("__qesm_m0_default_local"), "default export local binding missing");
        System.out.println("QinLinkedModuleDefaultExportRegexSmokeTestMain passed.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message + "\n" + "linked section:\n");
        }
    }
}
