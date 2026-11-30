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
        Map<String, String> importedTypeNames) {
    public QinLinkedModuleSection(Path file, int index, String source, String classSource) {
        this(file, index, source, classSource, Map.of());
    }

    public QinLinkedModuleSection {
        Objects.requireNonNull(file, "file cannot be null");
        if (index < 0) {
            throw new IllegalArgumentException("index cannot be negative");
        }
        source = source == null ? "" : source;
        classSource = classSource == null ? "" : classSource;
        importedTypeNames = importedTypeNames == null ? Map.of() : Map.copyOf(importedTypeNames);
    }
}
