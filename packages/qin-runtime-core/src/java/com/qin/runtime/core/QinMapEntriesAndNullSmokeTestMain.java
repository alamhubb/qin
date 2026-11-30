package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmMapObject;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinMapEntriesAndNullSmokeTestMain {
    private QinMapEntriesAndNullSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        verifyJavaNumberKeys();
        Path root = Files.createTempDirectory("qin-map-entries-null-");
        Path entry = root.resolve("main.qin");
        Files.writeString(entry, """
                const map = new Map([['a', 1], ['b', 2], ['a', 3], [null, null]]);
                const clone = new Map(map);
                const rows = [...map];
                let sum = 0;
                for (const [key, value] of map) { if (value !== null) sum += value; }
                let eachSum = 0;
                map.forEach((value, key, owner) => { if (value !== null && owner === map) eachSum += value; });
                const object = { value: 1 };
                const sameShape = { value: 1 };
                const identities = new Map([[object, null], [sameShape, 2]]);
                let invalid = false;
                try { new Map([1]); } catch (error) { invalid = true; }
                export const result = map.size === 3 && map.get('a') === 3 && map.get('b') === 2
                    && map.has(null) && map.get(null) === null && map.get('missing') === null
                    && map.keys().length === 3 && map.values().length === 3
                    && map.keys()[0] === 'a' && map.keys()[1] === 'b' && map.keys()[2] === null
                    && rows.length === 3 && rows[2][0] === null && rows[2][1] === null
                    && sum === 5 && eachSum === 5 && clone.size === 3 && clone.has(null)
                    && identities.size === 2 && identities.has(object) && identities.has(sameShape)
                    && identities.delete(object) && !identities.has(object) && identities.get(sameShape) === 2
                    && map.delete(null) && !map.delete(null) && map.size === 2 && clone.has(null)
                    && new Map(null).size === 0 && new Map().size === 0 && invalid;
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinMapEntries", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected JVM class output");
        }
        Object result;
        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {request.classOutputDir().toUri().toURL()},
                QinMapEntriesAndNullSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        if (!Boolean.TRUE.equals(result)) throw new IllegalStateException("Unexpected Map result: " + result);
        System.out.println("QinMapEntriesAndNullSmokeTestMain passed.");
    }

    private static void verifyJavaNumberKeys() {
        var map = new JavaEsmMapObject();
        map.set(1, "one");
        map.set(2.0f, "two");
        map.set(9_007_199_254_740_992L, "first long");
        map.set(9_007_199_254_740_993L, "second long");
        if (!"one".equals(map.get(1.0d)) || !"two".equals(map.get(2L))
                || !"first long".equals(map.get(9_007_199_254_740_992d))
                || !"second long".equals(map.get(9_007_199_254_740_993L)) || map.size != 4) {
            throw new IllegalStateException("Unexpected Map Java numeric keys: " + map.entries());
        }
    }
}
