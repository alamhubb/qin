package com.qin.lang.module.resolver;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Map;

/**
 * Rewritten source for one module before the final linked-source concatenation.
 */
public record QinLinkedModuleSection(
        Path file,
        int index,
        String source,
        String classSource,
        Map<String, String> importedTypeNames,
        Map<String, TypeAliasImport> importedTypeAliases,
        String typeAliasSource,
        Map<String, String> typeAliasNominalTypes,
        Map<String, String> localJvmTypeNames) {
    public QinLinkedModuleSection(Path file, int index, String source, String classSource) {
        this(file, index, source, classSource, Map.of());
    }

    public QinLinkedModuleSection(Path file, int index, String source, String classSource,
            Map<String, String> importedTypeNames) {
        this(file, index, source, classSource, importedTypeNames, Map.of(), "", Map.of(), Map.of());
    }

    public QinLinkedModuleSection(Path file, int index, String source, String classSource,
            Map<String, String> importedTypeNames, Map<String, TypeAliasImport> importedTypeAliases,
            String typeAliasSource, Map<String, String> typeAliasNominalTypes) {
        this(file, index, source, classSource, importedTypeNames, importedTypeAliases,
                typeAliasSource, typeAliasNominalTypes, Map.of());
    }

    public QinLinkedModuleSection {
        Objects.requireNonNull(file, "file cannot be null");
        if (index < 0) {
            throw new IllegalArgumentException("index cannot be negative");
        }
        source = source == null ? "" : source;
        classSource = classSource == null ? "" : classSource;
        importedTypeNames = importedTypeNames == null ? Map.of() : Map.copyOf(importedTypeNames);
        importedTypeAliases = Map.copyOf(importedTypeAliases);
        typeAliasSource = typeAliasSource == null ? "" : typeAliasSource;
        typeAliasNominalTypes = Map.copyOf(typeAliasNominalTypes);
        localJvmTypeNames = Map.copyOf(localJvmTypeNames);
    }

    public record TypeAliasImport(Path owner, String name) {}
}
