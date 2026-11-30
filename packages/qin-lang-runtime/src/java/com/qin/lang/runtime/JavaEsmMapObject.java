package com.qin.lang.runtime;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.AbstractMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Java-backed Map builtin object for Qin.
 */
public final class JavaEsmMapObject {
    public int size;

    private final LinkedHashMap<JavaEsmIdentityKey, Object> entries = new LinkedHashMap<>();

    public JavaEsmMapObject() {
    }

    public JavaEsmMapObject(Object initialEntries) {
        if (initialEntries == null) return;
        for (Object entry : JavaEsmGlobal.asIterableForOf(initialEntries)) {
            if (entry == null || entry instanceof CharSequence || entry instanceof Number
                    || entry instanceof Boolean || entry instanceof Character) {
                throw new IllegalArgumentException("Map constructor expects key/value entries");
            }
            set(JavaEsmGlobal.__qin_member_get__(entry, 0), JavaEsmGlobal.__qin_member_get__(entry, 1));
        }
    }

    public JavaEsmMapObject set(Object key, Object value) {
        entries.put(JavaEsmIdentityKey.of(key), value);
        size = entries.size();
        return this;
    }

    public int getSize() {
        return size;
    }

    public Object get(Object key) {
        return entries.get(JavaEsmIdentityKey.of(key));
    }

    public boolean has(Object key) {
        return entries.containsKey(JavaEsmIdentityKey.of(key));
    }

    public boolean delete(Object key) {
        int previousSize = entries.size();
        entries.remove(JavaEsmIdentityKey.of(key));
        size = entries.size();
        return size != previousSize;
    }

    public void clear() {
        entries.clear();
        size = 0;
    }

    public List<Object> keys() {
        List<Object> keys = new ArrayList<>();
        for (JavaEsmIdentityKey key : entries.keySet()) {
            keys.add(key.value());
        }
        return keys;
    }

    public List<Object> values() {
        return new ArrayList<>(entries.values());
    }

    public List<Object> entries() {
        List<Object> rows = new ArrayList<>();
        for (Map.Entry<JavaEsmIdentityKey, Object> entry : entries.entrySet()) {
            rows.add(new ArrayList<>(Arrays.asList(entry.getKey().value(), entry.getValue())));
        }
        return rows;
    }

    public Object forEach(Object callback) {
        for (Map.Entry<JavaEsmIdentityKey, Object> entry : entries.entrySet()) {
            JavaEsmGlobal.callRuntimeCallable(callback, entry.getValue(), entry.getKey().value(), this);
        }
        return null;
    }

    List<Map.Entry<Object, Object>> rawEntryList() {
        List<Map.Entry<Object, Object>> raw = new ArrayList<>();
        for (Map.Entry<JavaEsmIdentityKey, Object> entry : entries.entrySet()) {
            raw.add(new AbstractMap.SimpleImmutableEntry<>(entry.getKey().value(), entry.getValue()));
        }
        return raw;
    }
}
