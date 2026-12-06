package com.qin.debug.lsp;

import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiClassType;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiModifier;
import com.intellij.psi.PsiModifierListOwner;
import com.intellij.psi.PsiType;
import com.intellij.psi.PsiTypes;
import com.intellij.psi.util.InheritanceUtil;
import com.qin.semantic.QinJpaProperties;
import com.qin.semantic.QinJpaProperties.Access;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

final class QinJpaColumnReference {
    private QinJpaColumnReference() { }

    static PsiElement resolve(PsiClass entity, String name) {
        if (!annotated(entity, "Entity")) return null;
        var hierarchy = new ArrayList<QinJpaProperties.Owner<PsiModifierListOwner, PsiType>>();
        var visited = new HashSet<PsiClass>();
        for (PsiClass owner = entity; owner != null && visited.add(owner); owner = owner.getSuperClass()) {
            if (!annotated(owner, "Entity") && !annotated(owner, "MappedSuperclass")) continue;
            var members = new ArrayList<QinJpaProperties.Member<PsiModifierListOwner, PsiType>>();
            for (var field : owner.getFields()) {
                members.add(member(field.getName(), Access.FIELD, field, field.getType()));
            }
            for (String prefix : List.of("is", "get")) {
                for (var method : owner.getMethods()) {
                    PsiType type = method.getReturnType();
                    if (type == null || !method.getName().startsWith(prefix) || !method.getParameterList().isEmpty()) continue;
                    String property = QinJpaProperties.getterProperty(method.getName(), PsiTypes.booleanType().equals(type));
                    if (property != null) members.add(member(property, Access.PROPERTY, method, type));
                }
            }
            hierarchy.add(new QinJpaProperties.Owner<>(access(owner), members));
        }
        var result = QinJpaProperties.column(hierarchy, name);
        return result == null ? null : result.element();
    }

    private static QinJpaProperties.Member<PsiModifierListOwner, PsiType> member(
            String name, Access kind, PsiModifierListOwner element, PsiType type) {
        var annotations = new HashSet<String>();
        for (var annotation : element.getAnnotations()) {
            String qualified = annotation.getQualifiedName();
            if (qualified != null && qualified.startsWith(QinJpaProperties.JAKARTA)) {
                annotations.add(qualified.substring(QinJpaProperties.JAKARTA.length()));
            }
        }
        PsiClass typeClass = type instanceof PsiClassType classType ? classType.resolve() : null;
        boolean basic = !PsiTypes.voidType().equals(type) && (typeClass == null || (!annotated(typeClass, "Entity")
                && !annotated(typeClass, "Embeddable") && !isType(typeClass, "java.util.Map")
                && !isType(typeClass, "java.util.Collection")));
        return new QinJpaProperties.Member<>(name, kind, access(element), element, type, annotations,
                element.hasModifierProperty(PsiModifier.STATIC), element.hasModifierProperty(PsiModifier.TRANSIENT), basic);
    }

    private static boolean annotated(PsiModifierListOwner element, String name) {
        return element.getAnnotation(QinJpaProperties.JAKARTA + name) != null;
    }

    private static Access access(PsiModifierListOwner element) {
        var annotation = element.getAnnotation(QinJpaProperties.JAKARTA + "Access");
        var value = annotation == null ? null : annotation.findAttributeValue("value");
        if (value == null) return null;
        String text = value.getText();
        if (text.endsWith(".PROPERTY") || text.equals("PROPERTY")) return Access.PROPERTY;
        if (text.endsWith(".FIELD") || text.equals("FIELD")) return Access.FIELD;
        return null;
    }

    private static boolean isType(PsiClass type, String qualifiedName) {
        return qualifiedName.equals(type.getQualifiedName()) || InheritanceUtil.isInheritor(type, qualifiedName);
    }
}
