package com.qin.parser;

import com.qin.semantic.QinJpaProperties;
import com.qin.semantic.QinJpaProperties.Access;
import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;

import javax.lang.model.element.Modifier;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Source-side adapter for the compiler's JPA column selection rules. */
final class QinJavaEntitySymbols {
    private static final String JPA = QinJpaProperties.JAKARTA;

    private record JavaType(String pkg, List<String> imports, ClassTree tree) {
        String qualify(String name) { return pkg.isEmpty() ? name : pkg + "." + name; }

        String resolve(String name, Set<String> knownTypes) {
            if (name.contains(".")) return name;
            for (var item : imports) if (item.endsWith("." + name)) return item;
            String local = qualify(name);
            if (knownTypes.contains(local)) return local;
            for (var item : imports) {
                if (!item.endsWith(".*")) continue;
                String candidate = item.substring(0, item.length() - 1) + name;
                if (knownTypes.contains(candidate) || standardClass(candidate) != null) return candidate;
            }
            return "java.lang." + name;
        }

        List<AnnotationTree> jpa(ModifiersTree modifiers) {
            return modifiers.getAnnotations().stream().filter(annotation -> {
                String name = annotation.getAnnotationType().toString();
                if (name.contains(".")) return name.startsWith(JPA);
                String explicit = imports.stream().filter(item -> item.endsWith("." + name)).findFirst().orElse(null);
                return explicit == null ? imports.contains(JPA + "*") : explicit.equals(JPA + name);
            }).map(annotation -> (AnnotationTree) annotation).toList();
        }

        boolean has(String annotation) { return annotations(jpa(tree.getModifiers())).contains(annotation); }
    }

    private QinJavaEntitySymbols() { }

    static Map<String, Map<String, Map<String, String>>> scan(Path sourceRoot) throws IOException {
        if (!Files.isDirectory(sourceRoot)) return Map.of();
        List<Path> paths;
        try (var files = Files.walk(sourceRoot)) {
            paths = files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }
        if (paths.isEmpty()) return Map.of();
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("A JDK is required to read Java entity sources");
        Map<String, JavaType> types = new LinkedHashMap<>();
        try (var manager = compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            var task = (JavacTask) compiler.getTask(null, manager, ignored -> { }, List.of("-proc:none"), null,
                    manager.getJavaFileObjectsFromPaths(paths));
            for (CompilationUnitTree file : task.parse()) {
                String pkg = file.getPackageName() == null ? "" : file.getPackageName().toString();
                List<String> imports = file.getImports().stream().filter(item -> !item.isStatic())
                        .map(item -> item.getQualifiedIdentifier().toString()).toList();
                for (Tree declaration : file.getTypeDecls()) {
                    if (declaration instanceof ClassTree tree) {
                        var type = new JavaType(pkg, imports, tree);
                        types.put(type.qualify(tree.getSimpleName().toString()), type);
                    }
                }
            }
        }
        Map<String, Map<String, Map<String, String>>> result = new LinkedHashMap<>();
        for (var entry : types.entrySet()) {
            JavaType type = entry.getValue();
            if (!type.has("Entity")) continue;
            var columns = new LinkedHashMap<String, String>();
            for (var column : QinJpaProperties.columns(hierarchy(type, types))) columns.put(column.name(), column.type());
            result.computeIfAbsent("java:" + type.pkg(), ignored -> new LinkedHashMap<>())
                    .put(type.tree().getSimpleName().toString(), columns);
        }
        return result;
    }

    private static List<QinJpaProperties.Owner<Tree, String>> hierarchy(JavaType type, Map<String, JavaType> types) {
        var hierarchy = new ArrayList<QinJpaProperties.Owner<Tree, String>>();
        var visited = new HashSet<JavaType>();
        for (JavaType owner = type; owner != null && visited.add(owner); owner = parent(owner, types)) {
            if (!owner.has("Entity") && !owner.has("MappedSuperclass")) continue;
            var members = new ArrayList<QinJpaProperties.Member<Tree, String>>();
            for (Tree item : owner.tree().getMembers()) {
                if (item instanceof VariableTree field) {
                    members.add(member(owner, field.getName().toString(), Access.FIELD, field.getModifiers(), field, field.getType(), types));
                }
            }
            for (String prefix : List.of("is", "get")) {
                for (Tree item : owner.tree().getMembers()) {
                    if (!(item instanceof MethodTree method) || !method.getParameters().isEmpty() || method.getReturnType() == null
                            || !method.getName().toString().startsWith(prefix)) continue;
                    String property = QinJpaProperties.getterProperty(method.getName().toString(), method.getReturnType().toString().equals("boolean"));
                    if (property != null) members.add(member(owner, property, Access.PROPERTY, method.getModifiers(), method, method.getReturnType(), types));
                }
            }
            hierarchy.add(new QinJpaProperties.Owner<>(access(owner.jpa(owner.tree().getModifiers())), members));
        }
        return hierarchy;
    }

    private static QinJpaProperties.Member<Tree, String> member(JavaType owner, String name, Access kind,
            ModifiersTree modifiers, Tree element, Tree type, Map<String, JavaType> types) {
        List<AnnotationTree> annotations = owner.jpa(modifiers);
        String typeName = type.toString();
        return new QinJpaProperties.Member<>(name, kind, access(annotations), element, typeName, annotations(annotations),
                modifiers.getFlags().contains(Modifier.STATIC), modifiers.getFlags().contains(Modifier.TRANSIENT),
                !typeName.equals("void") && basic(typeName, owner, types, new HashSet<>()));
    }

    private static boolean basic(String raw, JavaType owner, Map<String, JavaType> types, Set<String> visited) {
        String base = raw.split("<", 2)[0];
        String name = owner.resolve(base, types.keySet());
        if (!visited.add(name)) return true;
        JavaType local = types.get(name);
        if (local != null) {
            if (local.has("Entity") || local.has("Embeddable")) return false;
            var inherited = new ArrayList<Tree>(local.tree().getImplementsClause());
            if (local.tree().getExtendsClause() != null) inherited.add(local.tree().getExtendsClause());
            return inherited.stream().allMatch(type -> basic(type.toString(), local, types, visited));
        }
        Class<?> platform = standardClass(name);
        return platform == null || !Collection.class.isAssignableFrom(platform) && !Map.class.isAssignableFrom(platform);
    }

    private static JavaType parent(JavaType type, Map<String, JavaType> types) {
        Tree parent = type.tree().getExtendsClause();
        return parent == null ? null : types.get(type.resolve(parent.toString().split("<", 2)[0], types.keySet()));
    }

    private static Class<?> standardClass(String name) {
        if (!name.startsWith("java.")) return null;
        try { return Class.forName(name, false, null); }
        catch (ClassNotFoundException ignored) { return null; }
    }

    private static Set<String> annotations(List<AnnotationTree> entries) {
        var names = new HashSet<String>();
        for (var item : entries) names.add(simpleName(item.getAnnotationType().toString()));
        return names;
    }

    private static Access access(List<AnnotationTree> annotations) {
        for (var item : annotations) {
            if (!simpleName(item.getAnnotationType().toString()).equals("Access") || item.getArguments().isEmpty()) continue;
            String argument = item.getArguments().getFirst().toString();
            if (argument.endsWith("PROPERTY")) return Access.PROPERTY;
            if (argument.endsWith("FIELD")) return Access.FIELD;
        }
        return null;
    }

    private static String simpleName(String name) { return name.substring(name.lastIndexOf('.') + 1); }
}
