package com.qin.debug.lsp;

import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.openapi.application.PathManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.extensions.PluginId;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.lsp.api.LspServerDescriptor;
import com.intellij.platform.lsp.api.LspServerSupportProvider;
import com.intellij.platform.lsp.api.LspServerSupportProvider.LspServerStarter;
import com.intellij.platform.lsp.api.customization.LspCustomization;
import com.intellij.platform.lsp.api.customization.LspSemanticTokensSupport;
import com.intellij.psi.PsiFile;
import com.qin.debug.QinLogger;
import org.eclipse.lsp4j.ConfigurationItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class QinLspServerSupportProvider implements LspServerSupportProvider {
    private static final Logger LOG = Logger.getInstance(QinLspServerSupportProvider.class);
    private static final Map<String, Object> QIN_TYPESCRIPT_CONFIGURATION = Map.of(
            "inlayHints", Map.of(
                    "variableTypes", Map.of("enabled", true),
                    "parameterNames", Map.of("enabled", "literals")));
    private static final LspCustomization QIN_CUSTOMIZATION = new LspCustomization() {
        private final LspSemanticTokensSupport semanticTokens = new LspSemanticTokensSupport() {
            @Override
            public boolean shouldAskServerForSemanticTokens(@NotNull PsiFile file) {
                return QinPsiTree.isQinFile(file);
            }

            @Override
            public @NotNull List<String> getTokenModifiers() {
                return List.of("declaration", "readonly", "defaultLibrary", "local", "static", "qinNativeMember");
            }

            @Override
            public @Nullable TextAttributesKey getTextAttributesKey(
                    @NotNull String tokenType, @NotNull List<String> modifiers) {
                return QinSymbolHighlights.semanticTokenHighlight(tokenType, modifiers);
            }
        };

        @Override
        public @NotNull LspSemanticTokensSupport getSemanticTokensCustomizer() {
            return semanticTokens;
        }
    };

    @Override
    public void fileOpened(
            @NotNull Project project,
            @NotNull VirtualFile file,
            @NotNull LspServerStarter serverStarter) {
        if (!isLspFile(file)) {
            return;
        }

        try {
            if (file.getFileType() == QinLspFileType.INSTANCE) {
                startInstalledQin(project, serverStarter);
            } else {
                startWorkspaceLanguage(project, file, serverStarter);
            }
        } catch (IllegalArgumentException | IllegalStateException configurationError) {
            LOG.warn("Cannot start Qin LSP: " + configurationError.getMessage());
        }
    }

    private static void startInstalledQin(Project project, LspServerStarter serverStarter) {
        var plugin = PluginManagerCore.getPlugin(PluginId.getId("com.qin.idea"));
        if (plugin == null || plugin.getPluginPath() == null) {
            throw new IllegalStateException("Cannot locate the Qin IDEA plugin installation");
        }
        Path runtimeRoot = plugin.getPluginPath().resolve("qin-lsp");
        var language = QinLspLanguageRegistry.loadInstalledQin(runtimeRoot);
        var command = QinLspServerCommandLineFactory.createInstalledSpec(runtimeRoot, language,
                Path.of(PathManager.getLogPath(), "qin-lsp"));
        serverStarter.ensureServerStarted(new QinLspServerDescriptor(project, language, command));
    }

    private static void startWorkspaceLanguage(Project project, VirtualFile file, LspServerStarter serverStarter) {
        String basePath = project.getBasePath();
        Path workspaceRoot = QinLspLanguageRegistry.findWorkspaceRoot(basePath == null ? null : Path.of(basePath));
        if (workspaceRoot == null && file.isInLocalFileSystem()) {
            workspaceRoot = QinLspLanguageRegistry.findWorkspaceRoot(file.toNioPath());
        }
        if (workspaceRoot == null) {
            LOG.warn("Qin LSP workspace not found for " + file.getPath() + ". Set QIN_LSP_WORKSPACE_ROOT to the qinall workspace.");
            return;
        }

        QinLogger.ensureInitialized(project, workspaceRoot.toString());
        QinLogger.info("[LSP] fileOpened path=" + file.getPath()
                + " extension=" + file.getExtension()
                + " workspaceRoot=" + workspaceRoot);
        QinLspLanguage language = QinLspLanguageRegistry.fromExtension(workspaceRoot, file.getExtension());
        if (language == null) {
            QinLogger.info("[LSP] No registered language for extension=" + file.getExtension());
            return;
        }

        QinLogger.info("[LSP] Matched language id=" + language.id()
                + " displayName=" + language.displayName()
                + " serverBundle=" + language.serverBundlePath());
        serverStarter.ensureServerStarted(new QinLspServerDescriptor(project, language,
                QinLspServerCommandLineFactory.createSpec(workspaceRoot, language)));
    }

    private static boolean isLspFile(VirtualFile file) {
        FileType type = file.getFileType();
        return type == QinLspFileType.INSTANCE || type == OvsLspFileType.INSTANCE || type == CsstsLspFileType.INSTANCE;
    }

    private static final class QinLspServerDescriptor extends LspServerDescriptor {
        private final QinLspLanguage language;
        private final QinLspServerCommandSpec command;

        private QinLspServerDescriptor(Project project, QinLspLanguage language, QinLspServerCommandSpec command) {
            super(project, language.displayName());
            this.language = language;
            this.command = command;
        }

        @Override
        public boolean isSupportedFile(@NotNull VirtualFile file) {
            boolean supported = language.matchesExtension(file.getExtension());
            QinLogger.debug("[LSP] isSupportedFile path=" + file.getPath()
                    + " extension=" + file.getExtension()
                    + " language=" + language.id()
                    + " supported=" + supported);
            return supported;
        }

        @Override
        public @NotNull GeneralCommandLine createCommandLine() {
            return QinLspServerCommandLineFactory.create(command);
        }

        @Override
        public @NotNull LspCustomization getLspCustomization() {
            return language.matchesExtension("qin") ? QIN_CUSTOMIZATION : super.getLspCustomization();
        }

        @Override
        public Object createInitializationOptions() {
            return language.matchesExtension("qin") ? Map.of("qin", Map.of("ideaNativeMethodNavigation", true))
                    : super.createInitializationOptions();
        }

        @Override
        public Object getWorkspaceConfiguration(@NotNull ConfigurationItem item) {
            String section = item.getSection();
            if (language.matchesExtension("qin") && ("typescript".equals(section) || "javascript".equals(section))) {
                return QIN_TYPESCRIPT_CONFIGURATION;
            }
            return super.getWorkspaceConfiguration(item);
        }
    }

}
