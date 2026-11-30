package com.qin.lang.pipeline.cfa;

import com.qin.lang.module.resolver.QinLinkedModuleSource;
import com.qin.lang.sema.esm.QinEsmSemanticModel;
import com.qin.lang.ir.QinIrClassDeclaration;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Map;

public record QinCfaModuleClassCompileResult(
        Path projectRoot,
        Path sourceFile,
        QinLinkedModuleSource linkedSource,
        QinEsmSemanticModel semanticModel,
        QinCfaModuleClassFile initializerClass,
        List<QinCfaModuleClassFile> moduleClasses,
        Map<String, QinIrClassDeclaration> declarationIndex) {
    public QinCfaModuleClassCompileResult(
            Path projectRoot, Path sourceFile, QinLinkedModuleSource linkedSource,
            QinEsmSemanticModel semanticModel, QinCfaModuleClassFile initializerClass,
            List<QinCfaModuleClassFile> moduleClasses) {
        this(projectRoot, sourceFile, linkedSource, semanticModel, initializerClass, moduleClasses, Map.of());
    }

    public QinCfaModuleClassCompileResult {
        Objects.requireNonNull(projectRoot, "projectRoot cannot be null");
        Objects.requireNonNull(sourceFile, "sourceFile cannot be null");
        Objects.requireNonNull(linkedSource, "linkedSource cannot be null");
        Objects.requireNonNull(semanticModel, "semanticModel cannot be null");
        Objects.requireNonNull(moduleClasses, "moduleClasses cannot be null");
        moduleClasses = List.copyOf(moduleClasses);
        declarationIndex = declarationIndex == null ? Map.of() : Map.copyOf(declarationIndex);
    }

    public boolean isRuntimeModule(QinCfaModuleClassFile module) {
        return linkedSource.moduleGraph().runtimeModules().contains(module.sourceFile());
    }
}
