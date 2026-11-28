package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrJavaClassLiteralExpression;
import com.qin.lang.ir.QinIrBuiltinCallExpression;
import com.qin.lang.ir.QinIrStaticMethodCallExpression;
import com.qin.lang.ir.QinIrStringLiteral;

import java.lang.annotation.Annotation;
import java.lang.invoke.MethodType;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class QinJpaColumn {
    private static final String JPA = "jakarta.persistence.";
    private static final Set<String> NON_COLUMNS = Set.of(
            "Transient", "OneToOne", "OneToMany", "ManyToOne", "ManyToMany",
            "Embedded", "EmbeddedId", "ElementCollection");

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
        Class<?> propertyType = propertyType(owner, propertyName);
        if (propertyType == null) {
            throw new IllegalArgumentException("QJS2001 No basic JPA property " + ownerName + "." + propertyName);
        }
        Class<?> boxed = MethodType.methodType(propertyType).wrap().returnType();
        return new QinIrStaticMethodCallExpression("QinOrm", "com.qin.orm.QinOrm", "column",
                List.of(typeLiteral, new QinIrStringLiteral(propertyName),
                        new QinIrJavaClassLiteralExpression(boxed.getSimpleName(), boxed.getName())));
    }

    private static Class<?> propertyType(Class<?> owner, String name) {
        String access = access(owner);
        if (access == null) {
            access = defaultAccess(owner);
        }
        for (Class<?> type = owner; type != Object.class && type != null; type = type.getSuperclass()) {
            if (!persistentType(type)) {
                continue;
            }
            String declaredAccess = access(type);
            String effectiveAccess = declaredAccess == null ? access : declaredAccess;
            Field field = declaredField(type, name);
            Method getter = getter(type, name);
            if (getter != null && ("PROPERTY".equals(access(getter))
                    || "PROPERTY".equals(effectiveAccess) && (field == null || !"FIELD".equals(access(field))))) {
                return basic(getter, getter.getReturnType()) ? getter.getReturnType() : null;
            }
            if (field != null && ("FIELD".equals(access(field)) || "FIELD".equals(effectiveAccess))) {
                return !Modifier.isTransient(field.getModifiers()) && basic(field, field.getType())
                        ? field.getType() : null;
            }
        }
        return null;
    }

    private static String defaultAccess(Class<?> owner) {
        for (Class<?> type = owner; type != Object.class && type != null; type = type.getSuperclass()) {
            if (!persistentType(type)) {
                continue;
            }
            for (Field field : type.getDeclaredFields()) {
                if (annotation(field, "Id") != null || annotation(field, "EmbeddedId") != null) {
                    return "FIELD";
                }
            }
            for (Method method : type.getDeclaredMethods()) {
                if (annotation(method, "Id") != null || annotation(method, "EmbeddedId") != null) {
                    return "PROPERTY";
                }
            }
        }
        return "FIELD";
    }

    private static boolean persistentType(Class<?> type) {
        return annotation(type, "Entity") != null || annotation(type, "MappedSuperclass") != null;
    }

    private static Field declaredField(Class<?> type, String name) {
        try {
            return type.getDeclaredField(name);
        } catch (NoSuchFieldException ignored) {
            return null;
        }
    }

    private static Method getter(Class<?> type, String name) {
        String suffix = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (String prefix : List.of("is", "get")) {
            try {
                Method method = type.getDeclaredMethod(prefix + suffix);
                if (!method.isBridge() && (prefix.equals("get") || method.getReturnType() == boolean.class)) {
                    return method;
                }
            } catch (NoSuchMethodException ignored) {
                // Continue to the other JavaBeans getter form.
            }
        }
        return null;
    }

    private static boolean basic(AnnotatedElement member, Class<?> type) {
        if (member instanceof java.lang.reflect.Member named && Modifier.isStatic(named.getModifiers())) {
            return false;
        }
        return type != void.class && !Collection.class.isAssignableFrom(type) && !Map.class.isAssignableFrom(type)
                && annotation(type, "Entity") == null && annotation(type, "Embeddable") == null
                && NON_COLUMNS.stream().noneMatch(name -> annotation(member, name) != null);
    }

    private static String access(AnnotatedElement member) {
        Annotation value = annotation(member, "Access");
        if (value == null) {
            return null;
        }
        try {
            return ((Enum<?>) value.annotationType().getMethod("value").invoke(value)).name();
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
