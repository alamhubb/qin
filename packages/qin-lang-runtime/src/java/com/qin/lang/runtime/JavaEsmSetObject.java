package com.qin.lang.runtime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Java-backed Set builtin object for Qin.
 */
public final class JavaEsmSetObject implements Iterable<Object> {
    public int size;

    private final LinkedHashSet<JavaEsmIdentityKey> values = new LinkedHashSet<>();

    public JavaEsmSetObject() {
    }

    public JavaEsmSetObject(Object initialValues) {
        if (initialValues == null) {
            return;
        }
        if (initialValues instanceof JavaEsmSetObject setObject) {
            for (Object value : setObject.values()) {
                add(value);
            }
            return;
        }
        if (initialValues instanceof Iterable<?> iterable) {
            for (Object value : iterable) {
                add(value);
            }
            return;
        }
        throw new IllegalArgumentException("Set constructor expects iterable value, got: "
                + initialValues.getClass().getName());
    }

    public int getSize() {
        return size;
    }

    public JavaEsmSetObject add(Object value) {
        values.add(JavaEsmIdentityKey.of(value));
        size = values.size();
        return this;
    }

    public boolean has(Object value) {
        return values.contains(JavaEsmIdentityKey.of(value));
    }

    public boolean delete(Object value) {
        boolean removed = values.remove(JavaEsmIdentityKey.of(value));
        size = values.size();
        return removed;
    }

    public void clear() {
        values.clear();
        size = 0;
    }

    public JavaEsmSetObject union(JavaEsmSetObject other) {
        JavaEsmSetObject result = new JavaEsmSetObject(this);
        result.values.addAll(other.values);
        result.size = result.values.size();
        return result;
    }

    public JavaEsmSetObject intersection(JavaEsmSetObject other) {
        JavaEsmSetObject result = new JavaEsmSetObject(this);
        result.values.retainAll(other.values);
        result.size = result.values.size();
        return result;
    }

    public JavaEsmSetObject difference(JavaEsmSetObject other) {
        JavaEsmSetObject result = new JavaEsmSetObject(this);
        result.values.removeAll(other.values);
        result.size = result.values.size();
        return result;
    }

    public JavaEsmSetObject symmetricDifference(JavaEsmSetObject other) {
        JavaEsmSetObject result = new JavaEsmSetObject(this);
        for (JavaEsmIdentityKey value : other.values) {
            if (!result.values.remove(value)) {
                result.values.add(value);
            }
        }
        result.size = result.values.size();
        return result;
    }

    public boolean isSubsetOf(JavaEsmSetObject other) {
        return other.values.containsAll(values);
    }

    public boolean isSupersetOf(JavaEsmSetObject other) {
        return values.containsAll(other.values);
    }

    public boolean isDisjointFrom(JavaEsmSetObject other) {
        return Collections.disjoint(values, other.values);
    }

    public Object forEach(Object callback) {
        for (JavaEsmIdentityKey value : values) {
            JavaEsmGlobal.callRuntimeCallable(callback, value.value(), value.value(), this);
        }
        return null;
    }

    public List<Object> values() {
        List<Object> result = new ArrayList<>();
        for (JavaEsmIdentityKey value : values) {
            result.add(value.value());
        }
        return result;
    }

    @Override
    public Iterator<Object> iterator() {
        return values().iterator();
    }
}
