package com.qin.semantic;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** JPA property selection for Qin column references and editor symbols. */
public final class QinJpaProperties {
    public static final String JAKARTA = "jakarta.persistence.";

    private static final Set<String> NON_COLUMNS = Set.of("Transient", "OneToOne", "OneToMany", "ManyToOne",
            "ManyToMany", "Embedded", "EmbeddedId", "ElementCollection");

    public enum Access { FIELD, PROPERTY }

    /** A field or zero-argument JavaBeans getter, normalized by its caller's Java model. */
    public record Member<T, V>(String name, Access kind, Access access, T element, V type,
                                Set<String> annotations, boolean staticMember, boolean transientField,
                                boolean basicType) {
        boolean id() { return annotations.contains("Id") || annotations.contains("EmbeddedId"); }
        boolean basic() {
            return !staticMember && !transientField && basicType && NON_COLUMNS.stream().noneMatch(annotations::contains);
        }
    }

    /** Persistent classes in order from the entity through its mapped superclasses. */
    public record Owner<T, V>(Access access, List<Member<T, V>> members) {
        public Owner { members = List.copyOf(members); }
    }

    private QinJpaProperties() { }

    public static <T, V> List<Member<T, V>> columns(List<Owner<T, V>> hierarchy) {
        Set<String> names = new LinkedHashSet<>();
        for (var owner : hierarchy) {
            for (var member : owner.members()) names.add(member.name());
        }
        return names.stream().map(name -> column(hierarchy, name)).filter(Objects::nonNull).toList();
    }

    public static <T, V> Member<T, V> column(List<Owner<T, V>> hierarchy, String name) {
        if (hierarchy.isEmpty()) return null;
        Access access = hierarchy.getFirst().access();
        if (access == null) access = defaultAccess(hierarchy);
        for (var owner : hierarchy) {
            Access effectiveAccess = owner.access() == null ? access : owner.access();
            var field = member(owner, name, Access.FIELD);
            var getter = member(owner, name, Access.PROPERTY);
            if (getter != null && (getter.access() == Access.PROPERTY
                    || effectiveAccess == Access.PROPERTY && (field == null || field.access() != Access.FIELD))) {
                return getter.basic() ? getter : null;
            }
            if (field != null && (field.access() == Access.FIELD || effectiveAccess == Access.FIELD)) {
                return field.basic() ? field : null;
            }
        }
        return null;
    }

    private static <T, V> Access defaultAccess(List<Owner<T, V>> hierarchy) {
        for (var owner : hierarchy) {
            if (owner.members().stream().anyMatch(member -> member.kind() == Access.FIELD && member.id())) return Access.FIELD;
            if (owner.members().stream().anyMatch(member -> member.kind() == Access.PROPERTY && member.id())) return Access.PROPERTY;
        }
        return Access.FIELD;
    }

    private static <T, V> Member<T, V> member(Owner<T, V> owner, String name, Access kind) {
        return owner.members().stream().filter(item -> item.kind() == kind && item.name().equals(name)).findFirst().orElse(null);
    }

    public static String getterProperty(String name, boolean primitiveBoolean) {
        String suffix;
        if (name.startsWith("is") && name.length() > 2 && primitiveBoolean) suffix = name.substring(2);
        else if (name.startsWith("get") && name.length() > 3) suffix = name.substring(3);
        else return null;
        if (suffix.length() > 1 && Character.isUpperCase(suffix.charAt(0)) && Character.isUpperCase(suffix.charAt(1))) return suffix;
        return Character.toLowerCase(suffix.charAt(0)) + suffix.substring(1);
    }
}
