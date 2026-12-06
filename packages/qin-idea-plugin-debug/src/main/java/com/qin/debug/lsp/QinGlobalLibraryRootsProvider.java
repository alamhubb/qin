package com.qin.debug.lsp;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.WriteAction;
import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.openapi.roots.AdditionalLibraryRootsProvider;
import com.intellij.openapi.roots.SyntheticLibrary;
import com.intellij.openapi.roots.ex.ProjectRootManagerEx;
import com.intellij.openapi.util.ModificationTracker;
import com.intellij.openapi.vfs.JarFileSystem;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.psi.search.GlobalSearchScope;
import com.qin.cli.QinGlobalPackages;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Makes installed JVM package metadata available to IDEA's Java PSI. */
public final class QinGlobalLibraryRootsProvider extends AdditionalLibraryRootsProvider implements BulkFileListener {
    private static final Logger LOG = Logger.getInstance(QinGlobalLibraryRootsProvider.class);
    static final ModificationTracker REGISTRY_MODIFICATIONS = () -> {
        var index = com.qin.constants.QinConstants.getQinHomeDir().resolve("global.json");
        try {
            return 31L * index.hashCode() + Files.getLastModifiedTime(index).hashCode() + Files.size(index);
        } catch (IOException error) {
            return index.hashCode();
        }
    };

    @Override
    public @NotNull Collection<VirtualFile> getRootsToWatch(@NotNull Project project) {
        var directory = LocalFileSystem.getInstance()
                .findFileByNioFile(com.qin.constants.QinConstants.getQinHomeDir());
        return directory == null ? List.of() : List.of(directory);
    }

    @Override
    public void after(@NotNull List<? extends VFileEvent> events) {
        String index = com.qin.constants.QinConstants.getQinHomeDir().resolve("global.json")
                .toString().replace('\\', '/');
        if (events.stream().noneMatch(event -> index.equals(event.getPath()))) return;
        ApplicationManager.getApplication().invokeLater(() -> {
            for (Project project : ProjectManager.getInstance().getOpenProjects()) {
                if (!project.isDisposed()) {
                    WriteAction.run(() -> ProjectRootManagerEx.getInstanceEx(project)
                            .makeRootsChange(() -> {}, false, true));
                    DaemonCodeAnalyzer.getInstance(project).restart();
                }
            }
        });
    }

    @Override
    public @NotNull Collection<SyntheticLibrary> getAdditionalProjectLibraries(@NotNull Project project) {
        try {
            List<VirtualFile> roots = new QinGlobalPackages().list().stream()
                    .flatMap(pkg -> pkg.classpath().stream())
                    .distinct()
                    .map(QinGlobalLibraryRootsProvider::jarRoot)
                    .filter(java.util.Objects::nonNull)
                    .toList();
            return roots.isEmpty() ? List.of()
                    : List.of(SyntheticLibrary.newImmutableLibrary(List.of(), roots, Set.of(), null));
        } catch (IOException | IllegalArgumentException error) {
            LOG.warn("Cannot read Qin global package roots", error);
            return List.of();
        }
    }

    static VirtualFile jarRoot(String path) {
        return JarFileSystem.getInstance().findFileByPath(path.replace('\\', '/') + "!/");
    }

    static GlobalSearchScope projectClasspath(Project project, List<QinGlobalPackages.InstalledPackage> installed) {
        Set<String> globalArchives = installed.stream().flatMap(pkg -> pkg.classpath().stream())
                .map(path -> path.replace('\\', '/'))
                .collect(Collectors.toSet());
        GlobalSearchScope all = GlobalSearchScope.allScope(project);
        return new GlobalSearchScope(project) {
            @Override
            public boolean contains(@NotNull VirtualFile file) {
                VirtualFile archive = JarFileSystem.getInstance().getVirtualFileForJar(file);
                return all.contains(file) && (archive == null || !globalArchives.contains(archive.getPath()));
            }

            @Override
            public boolean isSearchInModuleContent(@NotNull Module module) {
                return all.isSearchInModuleContent(module);
            }

            @Override
            public boolean isSearchInLibraries() {
                return true;
            }
        };
    }
}
