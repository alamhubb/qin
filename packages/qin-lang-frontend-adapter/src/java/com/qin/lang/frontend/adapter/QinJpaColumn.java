package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.semantic.QinJpaProperties;
import com.qin.semantic.QinJpaProperties.Access;

import java.lang.annotation.Annotation;
import java.lang.invoke.MethodType;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

final class QinJpaColumn {
    private static final String JPA = QinJpaProperties.JAKARTA;

    private QinJpaColumn() {}

    static QinIrExpression lower(String ownerName, String propertyName) {
        if (ownerName == null) {
            return null;
        }
        Class<?> owner;
        try {
            owner = Class.forName(ownerName, false, Thread.currentThread().getContextClassLoader());
        } catch (ClassNotFoundException | LinkageError unavailable) {
            return null;
        }
        if (annotation(owner, "Entity") == null) {
            return null;
        }

        var typeLiteral = new QinIrJavaClassLiteralExpression(owner.getSimpleName(), owner.getName());
        try {
            if (Modifier.isStatic(owner.getField(propertyName).getModifiers())) {
                return new QinIrBuiltinCallExpression("Global", "__qin_member_get__",
                        List.of(typeLiteral, new QinIrStringLiteral(propertyName)));
            }
        } catch (NoSuchFieldException ignored) {
            // A JPA attribute may use a private field or a JavaBeans getter.
        }
        var property = QinJpaProperties.column(hierarchy(owner), propertyName);
        if (property == null) {
            throw new IllegalArgumentException("QJS2001 No basic JPA property " + ownerName + "." + propertyName);
        }
        Class<?> boxed = MethodType.methodType(property.type()).wrap().returnType();
        return new QinIrStaticMethodCallExpression("QinOrm", "com.qin.orm.QinOrm", "column",
                List.of(typeLiteral, new QinIrStringLiteral(propertyName),
                        new QinIrJavaClassLiteralExpression(boxed.getSimpleName(), boxed.getName())));
    }

    private static List<QinJpaProperties.Owner<AnnotatedElement, Class<?>>> hierarchy(Class<?> owner) {
        var hierarchy = new ArrayList<QinJpaProperties.Owner<AnnotatedElement, Class<?>>>();
        for (Class<?> type = owner; type != Object.class && type != null; type = type.getSuperclass()) {
            if (annotation(type, "Entity") == null && annotation(type, "MappedSuperclass") == null) continue;
            var members = new ArrayList<QinJpaProperties.Member<AnnotatedElement, Class<?>>>();
            for (var field : type.getDeclaredFields()) {
                members.add(member(field.getName(), Access.FIELD, field, field.getType(), field.getModifiers()));
            }
            for (String prefix : List.of("is", "get")) {
                for (var method : type.getDeclaredMethods()) {
                    if (method.isBridge() || method.getParameterCount() != 0 || !method.getName().startsWith(prefix)) continue;
                    String property = QinJpaProperties.getterProperty(method.getName(), method.getReturnType() == boolean.class);
                    if (property != null) members.add(member(property, Access.PROPERTY, method, method.getReturnType(), method.getModifiers()));
                }
            }
            hierarchy.add(new QinJpaProperties.Owner<>(access(type), members));
        }
        return hierarchy;
    }

    private static QinJpaProperties.Member<AnnotatedElement, Class<?>> member(
            String name, Access kind, AnnotatedElement member, Class<?> type, int modifiers) {
        Set<String> annotations = java.util.Arrays.stream(member.getDeclaredAnnotations()).map(value -> value.annotationType().getName())
                .filter(value -> value.startsWith(JPA)).map(value -> value.substring(JPA.length())).collect(Collectors.toSet());
        boolean basicType = type != void.class && !Collection.class.isAssignableFrom(type) && !Map.class.isAssignableFrom(type)
                && annotation(type, "Entity") == null && annotation(type, "Embeddable") == null;
        return new QinJpaProperties.Member<>(name, kind, access(member), member, type, annotations,
                Modifier.isStatic(modifiers), kind == Access.FIELD && Modifier.isTransient(modifiers), basicType);
    }

    private static Access access(AnnotatedElement member) {
        Annotation value = annotation(member, "Access");
        if (value == null) {
            return null;
        }
        try {
            return Access.valueOf(((Enum<?>) value.annotationType().getMethod("value").invoke(value)).name());
        } catch (ReflectiveOperationException error) {
            throw new IllegalArgumentException("Cannot read JPA access metadata for " + member, error);
        }
    }

    private static Annotation annotation(AnnotatedElement member, String name) {
        for (Annotation value : member.getDeclaredAnnotations()) {
            if (value.annotationType().getName().equals(JPA + name)) {
                return value;
            }
        }
        return null;
    }
}
