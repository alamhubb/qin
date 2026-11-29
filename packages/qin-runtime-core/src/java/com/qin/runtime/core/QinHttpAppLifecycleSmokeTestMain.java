package com.qin.runtime.core;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public final class QinHttpAppLifecycleSmokeTestMain {
    private static final AtomicInteger active = new AtomicInteger();
    private static final List<String> events = new ArrayList<>();
    private static QinHttpApp candidate;

    public static QinHttpApp app() {
        return candidate;
    }

    public static void main(String[] args) throws Exception {
        QinHttpApp first = application("first");
        candidate = first;
        QinFullstackMain.BuildArtifacts runtime = artifacts();
        if (active.get() != 0) {
            throw new AssertionError("Build started background work");
        }
        runtime.start();
        runtime.start();
        for (int index = 0; index < 3; index++) {
            candidate = application("next" + index);
            replace(runtime, artifacts());
            assertActive(1);
        }
        candidate = application("failed").onStart(() -> {
            throw new IllegalStateException("Expected startup failure");
        });
        try {
            replace(runtime, artifacts());
            throw new AssertionError("Expected failed replacement");
        } catch (IllegalStateException expected) {
            assertActive(1);
        }
        QinHttpRequest request = new QinHttpRequest("GET", "/test", "", Map.of(), new byte[0], Map.of());
        if (!"next2".equals(new String(runtime.handleHttpRequest(request).body(), java.nio.charset.StandardCharsets.UTF_8))) {
            throw new AssertionError("Failed replacement lost the previous backend");
        }
        runtime.close();
        runtime.close();
        assertActive(0);
        if (runtime.handleHttpRequest(request).status() != 503) {
            throw new AssertionError("Closed backend accepted a request");
        }
        AtomicInteger cleanup = new AtomicInteger();
        QinHttpApp partial = QinHttpApp.create()
                .onClose(() -> cleanup.incrementAndGet())
                .onClose(() -> { throw new IllegalStateException("Expected cleanup failure"); })
                .onStart(() -> { throw new IllegalArgumentException("Expected startup failure"); });
        try {
            partial.start();
            throw new AssertionError("Expected partial startup failure");
        } catch (IllegalArgumentException expected) {
            if (cleanup.get() != 1 || expected.getSuppressed().length != 1) {
                throw new AssertionError("Partial startup did not clean all resources");
            }
        }
        System.out.println("QinHttpAppLifecycleSmokeTestMain passed " + events);
    }

    private static QinHttpApp application(String name) {
        return QinHttpApp.create()
                .get("/test", request -> QinHttpResponse.text(200, name))
                .onStart(() -> {
                    events.add("start " + name);
                    assertActive(0);
                    active.incrementAndGet();
                })
                .onClose(() -> {
                    events.add("close " + name);
                    active.decrementAndGet();
                    assertActive(0);
                });
    }

    private static void assertActive(int expected) {
        if (active.get() != expected) {
            throw new AssertionError("Expected " + expected + " active collectors, got " + active.get());
        }
    }

    private static QinFullstackMain.BuildArtifacts artifacts() throws Exception {
        Constructor<QinFullstackMain.BuildArtifacts> constructor = QinFullstackMain.BuildArtifacts.class
                .getDeclaredConstructor(Path.class, Path.class, Method.class, Method.class, QinFrontendEsmService.class);
        constructor.setAccessible(true);
        return constructor.newInstance(Path.of("."), Path.of("."), null,
                QinHttpAppLifecycleSmokeTestMain.class.getMethod("app"), null);
    }

    private static void replace(QinFullstackMain.BuildArtifacts runtime,
                                QinFullstackMain.BuildArtifacts next) throws Exception {
        Method update = QinFullstackMain.BuildArtifacts.class.getDeclaredMethod("updateFrom",
                QinFullstackMain.BuildArtifacts.class, List.class);
        update.setAccessible(true);
        try {
            update.invoke(runtime, next, List.of());
        } catch (InvocationTargetException failure) {
            throw (Exception) failure.getCause();
        }
    }
}
