package com.qin.debug.lsp;

import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class QinJavaImportTable {
    private final Map<String, JavaImport> importsByLocalName;

    private QinJavaImportTable(Map<String, JavaImport> importsByLocalName) {
        this.importsByLocalName = importsByLocalName;
    }

    static QinJavaImportTable fromFile(@NotNull PsiFile file) {
        Map<String, JavaImport> imports = new LinkedHashMap<>();
        for (QinImportBindings.ImportBinding binding : QinImportBindings.collect(file)) {
            String moduleName = QinModuleSpecifierFacts.javaModuleName(binding.moduleSpecifier());
            if (moduleName != null) {
                imports.put(binding.localName(),
                        new JavaImport(moduleName, binding.exportedName(), binding.localName()));
            }
        }
        return new QinJavaImportTable(imports);
    }

    static QinJavaImportTable fromElement(@NotNull PsiElement element) {
        PsiFile file = QinPsiTree.containingFile(element);
        return file == null ? new QinJavaImportTable(Map.of()) : fromFile(file);
    }

    @Nullable JavaImport find(String localName) {
        return importsByLocalName.get(localName);
    }

    List<JavaImport> imports() {
        return List.copyOf(importsByLocalName.values());
    }

    static @Nullable JavaImport findForSpecifierElement(@NotNull PsiElement element) {
        QinImportBindings.ImportBinding binding = QinImportBindings.findForSpecifierElement(element);
        if (binding == null) {
            return null;
        }
        String moduleName = QinModuleSpecifierFacts.javaModuleName(binding.moduleSpecifier());
        return moduleName == null
                ? null
                : new JavaImport(moduleName, binding.exportedName(), binding.localName());
    }

    record JavaImport(String moduleName, String exportedName, String localName) {
        String qualifiedClassName() {
            String packageName = moduleName.split("@", 2)[0];
            return packageName.isBlank() ? exportedName : packageName + "." + exportedName;
        }

        @Nullable String version() {
            int separator = moduleName.indexOf('@');
            return separator < 0 ? null : moduleName.substring(separator + 1);
        }

        String moduleSpecifier() {
            return "java:" + moduleName;
        }
    }

}
