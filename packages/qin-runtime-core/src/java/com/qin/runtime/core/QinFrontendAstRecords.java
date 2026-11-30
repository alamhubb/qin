package com.qin.runtime.core;

import com.slime.ast.AstNode;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/** Walks Slime's immutable record AST while retaining untouched nodes and their source locations. */
final class QinFrontendAstRecords {
    private static final ClassValue<Shape> SHAPES = new ClassValue<>() {
        @Override protected Shape computeValue(Class<?> type) {
            RecordComponent[] components = type.getRecordComponents();
            if (components == null) return new Shape(type, new Method[0], new Class<?>[0]);
            var accessors = new Method[components.length];
            var types = new Class<?>[components.length];
            for (int i = 0; i < components.length; i++) {
                accessors[i] = components[i].getAccessor();
                types[i] = components[i].getType();
            }
            return new Shape(type, accessors, types);
        }
    };

    static void forEachChild(AstNode node, Consumer<AstNode> consumer) {
        Shape shape = SHAPES.get(node.getClass());
        for (int i = 0; i < shape.types.length; i++) {
            if (!AstNode.class.isAssignableFrom(shape.types[i]) && shape.types[i] != List.class) continue;
            Object value = shape.read(node, i);
            if (value instanceof AstNode child) consumer.accept(child);
            if (value instanceof List<?> list) {
                for (Object item : list) if (item instanceof AstNode child) consumer.accept(child);
            }
        }
    }

    static AstNode rewrite(AstNode node, BiFunction<AstNode, AstNode, AstNode> visitor) {
        Shape shape = SHAPES.get(node.getClass());
        Object[] replacements = null;
        for (int i = 0; i < shape.types.length; i++) {
            if (!AstNode.class.isAssignableFrom(shape.types[i]) && shape.types[i] != List.class) continue;
            Object value = shape.read(node, i);
            Object rewritten = value instanceof AstNode child ? rewrite(child, visitor)
                    : value instanceof List<?> list ? rewriteList(list, visitor) : value;
            if (value != rewritten) {
                if (replacements == null) {
                    replacements = new Object[shape.types.length];
                    for (int j = 0; j < replacements.length; j++) replacements[j] = shape.read(node, j);
                }
                replacements[i] = rewritten;
            }
        }
        return visitor.apply(node, replacements == null ? node : shape.create(replacements));
    }

    private static List<?> rewriteList(List<?> list, BiFunction<AstNode, AstNode, AstNode> visitor) {
        List<Object> replacement = null;
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            if (item instanceof AstNode child) {
                AstNode rewritten = rewrite(child, visitor);
                if (child != rewritten) {
                    if (replacement == null) replacement = new ArrayList<>(list);
                    replacement.set(i, rewritten);
                }
            }
        }
        return replacement == null ? list : replacement;
    }

    private record Shape(Class<?> type, Method[] accessors, Class<?>[] types) {
        Object read(AstNode node, int index) {
            try {
                return accessors[index].invoke(node);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read frontend AST node " + type.getSimpleName(), error);
            }
        }

        AstNode create(Object[] values) {
            try {
                Constructor<?> constructor = type.getConstructor(types);
                return (AstNode) constructor.newInstance(values);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot rebuild frontend AST node " + type.getSimpleName(), error);
            }
        }
    }
}
