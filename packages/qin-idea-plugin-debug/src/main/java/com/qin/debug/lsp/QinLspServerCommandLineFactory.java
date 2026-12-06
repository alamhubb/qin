package com.qin.debug.lsp;

import com.intellij.execution.configurations.GeneralCommandLine;
import com.qin.debug.QinLogger;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class QinLspServerCommandLineFactory {
    private QinLspServerCommandLineFactory() {
    }

    static QinLspServerCommandSpec createSpec(Path workspaceRoot, QinLspLanguage language) {
        return createSpec(workspaceRoot, language, QinLspLanguageRegistry.resolveTypescriptSdk(workspaceRoot),
                workspaceRoot.resolve(".qin/lsp-glog"), null);
    }

    static QinLspServerCommandSpec createInstalledSpec(Path runtimeRoot, QinLspLanguage language, Path glogRoot) {
        Path parserJar = runtimeRoot.resolve("qin-parser.jar");
        Path tsdk = runtimeRoot.resolve("typescript/lib");
        Path worker = language.resolveServerPath(runtimeRoot).resolveSibling("qin-parser-worker.cjs");
        if (!Files.isRegularFile(parserJar) || !Files.isRegularFile(tsdk.resolve("typescript.js"))
                || !Files.isRegularFile(worker)) {
            throw new IllegalStateException("Qin LSP installation is incomplete at " + runtimeRoot);
        }
        return createSpec(runtimeRoot, language, tsdk, glogRoot, parserJar);
    }

    private static QinLspServerCommandSpec createSpec(Path workspaceRoot, QinLspLanguage language, Path tsdkPath,
                                                     Path glogRoot, Path parserJar) {
        Path serverPath = language.resolveServerPath(workspaceRoot);
        String node = QinLspLanguageRegistry.resolveNodeExecutable(workspaceRoot);
        Map<String, String> environment = new LinkedHashMap<>();
        environment.put("QIN_LSP_TYPESCRIPT_TSDK", tsdkPath.toString());
        environment.put("QIN_LSP_SOURCE_EXTENSION", "." + language.extension());
        environment.put("QIN_LSP_SERVICE_EXTENSION", language.serviceExtension());
        environment.put("QIN_LSP_GENERATED_PARSER_TARGET", language.generatedParserTarget());
        environment.put("QIN_LSP_GLOG_ROOT", glogRoot.toString());
        if ("qin".equals(language.id())) {
            environment.put("QIN_LSP_GLOBAL_PACKAGES", Path.of(System.getProperty("user.home"), ".qin", "global.json").toString());
        }
        if (parserJar != null) {
            environment.put("QIN_LSP_PARSER_JAR", parserJar.toString());
            Path bin = Path.of(System.getProperty("java.home"), "bin");
            Path java = Files.isRegularFile(bin.resolve("java.exe")) ? bin.resolve("java.exe") : bin.resolve("java");
            environment.put("QIN_LSP_JAVA", java.toString());
        }
        environment.put("NODE_OPTIONS", mergeNodeOptions(System.getenv("NODE_OPTIONS"), "--max-old-space-size=256"));
        putIfPresent(environment, "QIN_LSP_PARSER_PACKAGE", language.parserPackage());
        putIfPresent(environment, "QIN_LSP_COMPILER_PACKAGE", language.compilerPackage());

        QinLogger.info("[LSP] Command spec "
                + "language=" + language.id()
                + " node=" + node
                + " server=" + serverPath
                + " cwd=" + language.resolveServerRoot(workspaceRoot)
                + " tsdk=" + tsdkPath
                + " glogRoot=" + glogRoot
                + " sourceExtension=." + language.extension()
                + " serviceExtension=" + language.serviceExtension()
                + " generatedParserTarget=" + language.generatedParserTarget());

        return new QinLspServerCommandSpec(
                node,
                List.of(serverPath.toString(), "--stdio"),
                language.resolveServerRoot(workspaceRoot),
                StandardCharsets.UTF_8,
                Map.copyOf(environment));
    }

    static GeneralCommandLine create(Path workspaceRoot, QinLspLanguage language) {
        return create(createSpec(workspaceRoot, language));
    }

    static GeneralCommandLine create(QinLspServerCommandSpec spec) {
        GeneralCommandLine commandLine = new GeneralCommandLine(spec.executable());
        commandLine.addParameters(spec.arguments());
        commandLine.setWorkDirectory(spec.workDirectory().toFile());
        commandLine.setCharset(spec.charset());
        for (Map.Entry<String, String> entry : spec.environment().entrySet()) {
            commandLine.withEnvironment(entry.getKey(), entry.getValue());
        }
        return commandLine;
    }

    private static void putIfPresent(Map<String, String> environment, String key, String value) {
        if (value != null && !value.isBlank()) {
            environment.put(key, value);
        }
    }

    private static String mergeNodeOptions(String currentValue, String requiredOption) {
        if (currentValue == null || currentValue.isBlank()) {
            return requiredOption;
        }
        if (currentValue.contains(requiredOption)) {
            return currentValue;
        }
        return currentValue + " " + requiredOption;
    }

    static String resolveNodeExecutable(Path workspaceRoot) {
        return QinLspLanguageRegistry.resolveNodeExecutable(workspaceRoot);
    }
}
