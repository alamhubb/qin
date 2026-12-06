package com.qin.debug.lsp;

import com.intellij.openapi.util.NlsSafe;
import com.intellij.openapi.project.Project;
import com.intellij.psi.JavaPsiFacade;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiClassOwner;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiField;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiModifier;
import com.intellij.psi.PsiPolyVariantReferenceBase;
import com.intellij.psi.ResolveResult;
import com.intellij.psi.util.CachedValueProvider;
import com.intellij.psi.util.CachedValuesManager;
import com.intellij.psi.util.PsiModificationTracker;
import com.qin.cli.QinGlobalPackages;
import com.intellij.util.IncorrectOperationException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;

final class QinJavaReference extends PsiPolyVariantReferenceBase<PsiElement> {
    private final String identifier;

    QinJavaReference(@NotNull PsiElement element) {
        super(element, QinReferenceElements.referenceRange(element));
        this.identifier = QinReferenceElements.referenceName(element);
    }

    @Override
    public ResolveResult @NotNull [] multiResolve(boolean incompleteCode) {
        return CachedValuesManager.getCachedValue(myElement, () -> CachedValueProvider.Result.create(
                resolveInner(this, incompleteCode), PsiModificationTracker.MODIFICATION_COUNT,
                QinGlobalLibraryRootsProvider.REGISTRY_MODIFICATIONS));
    }

    @Override
    public @Nullable PsiElement resolve() {
        ResolveResult[] results = multiResolve(false);
        return results.length == 0 ? null : results[0].getElement();
    }

    @Override
    public @NotNull PsiElement handleElementRename(@NotNull @NlsSafe String newElementName)
            throws IncorrectOperationException {
        return QinPsiRenames.replaceLeafText(myElement, newElementName, "Qin Java reference");
    }

    private static ResolveResult @NotNull [] resolveInner(
            @NotNull QinJavaReference reference,
            boolean incompleteCode) {
        PsiElement element = reference.getElement();
        QinJavaImportTable importTable = QinJavaImportTable.fromElement(element);
        String qualifier = QinReferenceElements.previousQualifierName(element);
        if (qualifier != null) {
            QinJavaImportTable.JavaImport importedClass = importTable.find(qualifier);
            if (importedClass == null) {
                return ResolveResult.EMPTY_ARRAY;
            }
            PsiClass psiClass = reference.findClass(importedClass);
            if (psiClass == null) {
                return ResolveResult.EMPTY_ARRAY;
            }
            return reference.resolveClassMember(psiClass);
        }

        QinJavaImportTable.JavaImport specifierImport = QinJavaImportTable.findForSpecifierElement(element);
        if (specifierImport != null) {
            PsiClass psiClass = reference.findClass(specifierImport);
            return psiClass == null
                    ? ResolveResult.EMPTY_ARRAY
                    : new ResolveResult[]{new QinPsiResolveResult(psiClass)};
        }

        QinJavaImportTable.JavaImport importedClass = importTable.find(reference.identifier);
        if (importedClass == null) {
            return ResolveResult.EMPTY_ARRAY;
        }
        PsiClass psiClass = reference.findClass(importedClass);
        return psiClass == null
                ? ResolveResult.EMPTY_ARRAY
                : new ResolveResult[]{new QinPsiResolveResult(psiClass)};
    }

    private ResolveResult @NotNull [] resolveClassMember(@NotNull PsiClass psiClass) {
        List<ResolveResult> results = new ArrayList<>();
        for (PsiMethod method : psiClass.findMethodsByName(identifier, true)) {
            if (method.hasModifierProperty(PsiModifier.STATIC)) {
                results.add(new QinPsiResolveResult(method));
            }
        }
        PsiField field = psiClass.findFieldByName(identifier, true);
        if (field != null && field.hasModifierProperty(PsiModifier.STATIC)) {
            results.add(new QinPsiResolveResult(field));
        }
        if (results.isEmpty()) {
            PsiElement column = QinJpaColumnReference.resolve(psiClass, identifier);
            if (column != null) results.add(new QinPsiResolveResult(column));
        }
        return results.toArray(ResolveResult.EMPTY_ARRAY);
    }

    @Nullable
    private PsiClass findClass(@NotNull QinJavaImportTable.JavaImport imported) {
        Project project = QinPsiTree.project(myElement);
        JavaPsiFacade facade = JavaPsiFacade.getInstance(project);
        try {
            var registry = new QinGlobalPackages();
            var installed = registry.list();
            var scope = QinGlobalLibraryRootsProvider.projectClasspath(project, installed);
            var projectClasses = new HashMap<String, PsiClass>();
            java.util.function.Function<String, PsiClass> projectClass = name ->
                    projectClasses.computeIfAbsent(name, key -> facade.findClass(key, scope));
            // A missing sibling import must not hide references that can resolve.
            var bindings = QinJavaImportTable.fromElement(myElement).imports().stream()
                    .filter(binding -> installed.stream().anyMatch(pkg ->
                            pkg.classes().contains(binding.qualifiedClassName())
                                    && (binding.version() == null || binding.version().equals(pkg.version()))))
                    .map(binding -> new String[]{binding.moduleSpecifier(), binding.exportedName(), "Qin editor"})
                    .toList();
            var selection = registry.resolveImports(bindings, name -> projectClass.apply(name) != null, true);
            var selected = selection.requiredClasses().get(imported.qualifiedClassName());
            if (selection.preferredClasses().contains(imported.qualifiedClassName())) {
                selected = selection.requiredClasses().values().stream()
                        .filter(pkg -> pkg.classes().contains(imported.qualifiedClassName())
                                && selection.preferred().contains(pkg.classpath().getFirst()))
                        .findFirst().orElse(selected);
            }
            if (selected == null) {
                return imported.version() == null ? projectClass.apply(imported.qualifiedClassName()) : null;
            }
            if (imported.version() != null && !imported.version().equals(selected.version())) {
                return null;
            }
            var root = QinGlobalLibraryRootsProvider.jarRoot(selected.classpath().getFirst());
            var classFile = root == null ? null
                    : root.findFileByRelativePath(imported.qualifiedClassName().replace('.', '/') + ".class");
            if (classFile != null && QinPsiTree.psiFile(project, classFile) instanceof PsiClassOwner owner) {
                for (PsiClass psiClass : owner.getClasses()) {
                    if (imported.qualifiedClassName().equals(psiClass.getQualifiedName())) return psiClass;
                }
            }
            return null;
        } catch (IOException | IllegalArgumentException error) {
            return null;
        }
    }

    static boolean isJavaReferenceCandidate(@NotNull PsiElement element) {
        if (QinImportBindings.isAliasedLocalSpecifierElement(element)) {
            return false;
        }
        QinJavaImportTable importTable = QinJavaImportTable.fromElement(element);
        String qualifier = QinReferenceElements.previousQualifierName(element);
        if (qualifier != null) {
            return importTable.find(qualifier) != null;
        }
        if (isImportedAliasLocalReference(element)) {
            return false;
        }
        if (QinJavaImportTable.findForSpecifierElement(element) != null) {
            return true;
        }
        return importTable.find(QinReferenceElements.referenceName(element)) != null;
    }

    private static boolean isImportedAliasLocalReference(@NotNull PsiElement element) {
        String referenceName = QinReferenceElements.referenceName(element);
        QinJavaImportTable.JavaImport specifierImport = QinJavaImportTable.findForSpecifierElement(element);
        if (specifierImport != null
                && specifierImport.localName().equals(referenceName)
                && !specifierImport.exportedName().equals(specifierImport.localName())) {
            return true;
        }
        QinJavaImportTable.JavaImport javaImport = QinJavaImportTable.fromElement(element)
                .find(referenceName);
        return javaImport != null && !javaImport.exportedName().equals(javaImport.localName());
    }
}
