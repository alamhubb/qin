package com.qin.lang.module.resolver;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Resolved Qin module graph in dependency-first order.
 */
public record QinModuleGraph(
        Path entryFile,
        List<QinModuleSource> modules,
        Set<Path> runtimeModules) {
    public QinModuleGraph(Path entryFile, List<QinModuleSource> modules) {
        this(entryFile, modules, modules.stream().map(QinModuleSource::file).collect(Collectors.toSet()));
    }

    public QinModuleGraph {
        Objects.requireNonNull(entryFile, "entryFile cannot be null");
        Objects.requireNonNull(modules, "modules cannot be null");
        modules = List.copyOf(modules);
        runtimeModules = Set.copyOf(runtimeModules);
    }
}
