package com.qin.runtime.core;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QinSetOperationsSmokeTestMain {
    private QinSetOperationsSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-set-operations-");
        Path source = root.resolve("main.qin");
        Files.writeString(source, """
                const first = new Set([1, 2, 3]);
                const second = new Set([3, 4]);
                const joined = first.union(second);
                const overlap = first.intersection(second);
                const removed = first.difference(second);
                const symmetric = first.symmetricDifference(second);
                const empty = new Set();
                const joinedValues = [1, 2.5, -0, true, null, 'text'].join('|');
                const order = new Set(['a', 'b', 'c']);
                const extra = new Set(['b', 'd']);
                const object = { value: 1 };
                const sameShape = { value: 1 };
                const identities = new Set([object, null]);
                const otherIdentities = new Set([sameShape, null]);
                const identityUnion = identities.union(otherIdentities);
                const identityIntersection = identities.intersection(otherIdentities);
                function rejectsUnsupportedOperand() {
                    try { first.union([1, 2]); return false; }
                    catch (error) { return true; }
                }
                export const result = rejectsUnsupportedOperand() && joinedValues === '1|2.5|0|true||text'
                    && [].join() === '' && [1, 2].join(0) === '102' && joined.size === 4 && [...joined].join(',') === '1,2,3,4'
                    && overlap.size === 1 && overlap.has(3)
                    && removed.size === 2 && removed.has(1) && removed.has(2)
                    && symmetric.size === 3 && [...symmetric].join(',') === '1,2,4'
                    && overlap.isSubsetOf(first) && first.isSupersetOf(overlap)
                    && !first.isSubsetOf(second) && !first.isSupersetOf(second)
                    && removed.isDisjointFrom(second) && !first.isDisjointFrom(second)
                    && [...order.union(extra)].join(',') === 'a,b,c,d'
                    && [...order.intersection(extra)].join(',') === 'b'
                    && [...order.difference(extra)].join(',') === 'a,c'
                    && [...order.symmetricDifference(extra)].join(',') === 'a,c,d'
                    && empty.isSubsetOf(first) && empty.isDisjointFrom(first)
                    && first.union(first).size === 3 && first.intersection(first).size === 3
                    && first.difference(first).size === 0 && first.symmetricDifference(first).size === 0
                    && first.size === 3 && second.size === 2
                    && identityUnion.size === 3 && identityUnion.has(object) && identityUnion.has(sameShape)
                    && identityIntersection.size === 1 && identityIntersection.has(null)
                    && identities.difference(otherIdentities).has(object)
                    && !identities.difference(otherIdentities).has(sameShape);
                """);
        QinBuildRequest request = new QinBuildRequest(root, source, QinBuildTarget.JVM,
                "probe.QinSetOperations", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        if (build.classFile() == null || !Files.isRegularFile(build.classFile())) {
            throw new IllegalStateException("Expected JVM class output");
        }
        Object result;
        try (URLClassLoader loader = new URLClassLoader(
                new URL[] {request.classOutputDir().toUri().toURL()},
                QinSetOperationsSmokeTestMain.class.getClassLoader())) {
            result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
        }
        if (!Boolean.TRUE.equals(result)) throw new IllegalStateException("Unexpected Set result: " + result);
        System.out.println("QinSetOperationsSmokeTestMain passed.");
    }
}
