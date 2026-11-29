package com.qin.runtime.core;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Real Tomcat/MVC/WebSocket requests through the same listener across backend generations. */
public final class QinSpringUnifiedServerSmokeTestMain {
    private static QinHttpApp candidate;

    public static QinHttpApp app() { return candidate; }
    public static Object run() { return Map.of("ok", true); }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-unified-server-");
        Files.writeString(root.resolve("index.html"), "<html><body>frontend-one</body></html>");
        Path controller = root.resolve("HelloController.qin");
        Files.writeString(controller, """
                import { RestController, RequestMapping, GetMapping, RequestParam } from "java:org.springframework.web.bind.annotation";
                import { Autowired } from "java:org.springframework.beans.factory.annotation";
                import { Service } from "java:org.springframework.stereotype";
                @Service
                class HelloService {
                    message() { return "annotation-one"; }
                }
                @RestController
                @RequestMapping("/api")
                class HelloController {
                    @Autowired
                    service: HelloService;
                    @GetMapping("/annotated")
                    hello() { return this.service.message(); }
                }
                """);
        var compiled = com.qin.runtime.spring.QinSpringHostSupport.compileSources(
                QinSpringUnifiedServerSmokeTestMain.class.getClassLoader(), controller);
        AtomicInteger active = new AtomicInteger();
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        candidate = application("chain-one", active)
                .post("/api/annotated", request -> QinHttpResponse.text("chain-post"))
                .get("/api/error", request -> { throw new IllegalStateException("route failure"); })
                .get("/slow", request -> {
                    entered.countDown();
                    if (!release.await(15, TimeUnit.SECONDS)) throw new IllegalStateException("Test release missing");
                    return QinHttpResponse.text("completed-one");
                });
        compiled.springBeanClasses().forEach(candidate::component);
        QinFullstackMain.BuildArtifacts runtime = artifacts(root);
        runtime.start();
        try (QinSpringMvcHost host = new QinSpringMvcHost(runtime, true);
             HttpClient client = HttpClient.newHttpClient()) {
            host.start(0);
            String base = "http://127.0.0.1:" + host.port();
            assertResponse(client, base + "/", 200, "frontend-one");
            assertResponse(client, base + "/@qin/dev-client.js", 200, "createHotContext");
            assertResponse(client, base + "/api/chain/1002?q=hello%20world", 200, "chain-one:1002:hello world");
            assertResponse(client, base + "/api/annotated", 200, "annotation-one");
            var sharedPath = client.send(HttpRequest.newBuilder(URI.create(base + "/api/annotated"))
                    .POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
            if (sharedPath.statusCode() != 200 || !sharedPath.body().equals("chain-post")) {
                throw new AssertionError("Fluent and annotation methods did not share their path");
            }
            assertResponse(client, base + "/api/unknown", 404, "not found");
            assertResponse(client, base + "/api/error", 500, "{\"error\":\"route failure\"}");
            if (client.send(HttpRequest.newBuilder(URI.create(base + "/api/chain/1002"))
                    .POST(HttpRequest.BodyPublishers.ofString("x")).build(), HttpResponse.BodyHandlers.ofString())
                    .statusCode() != 405) throw new AssertionError("Expected chain method mismatch");

            LinkedBlockingQueue<String> messages = new LinkedBlockingQueue<>();
            WebSocket socket = client.newWebSocketBuilder().buildAsync(
                    URI.create(base.replace("http:", "ws:") + "/@qin/hmr"), new WebSocket.Listener() {
                        private final StringBuilder message = new StringBuilder();
                        @Override
                        public java.util.concurrent.CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                            message.append(data);
                            if (last) {
                                messages.add(message.toString());
                                message.setLength(0);
                            }
                            ws.request(1);
                            return null;
                        }
                    }).get(10, TimeUnit.SECONDS);
            expectMessage(messages, "connected");
            int samePort = host.port();
            CompletableFuture<HttpResponse<String>> slow = client.sendAsync(
                    HttpRequest.newBuilder(URI.create(base + "/slow")).build(), HttpResponse.BodyHandlers.ofString());
            if (!entered.await(10, TimeUnit.SECONDS)) throw new AssertionError("Slow request did not start");

            Files.writeString(controller, Files.readString(controller).replace("annotation-one", "annotation-two"));
            var replacementClasses = com.qin.runtime.spring.QinSpringHostSupport.compileSources(
                    QinSpringUnifiedServerSmokeTestMain.class.getClassLoader(), controller);
            candidate = application("chain-two", active);
            replacementClasses.springBeanClasses().forEach(candidate::component);
            QinFullstackMain.BuildArtifacts replacement = artifacts(root);
            CompletableFuture<Void> update = CompletableFuture.runAsync(() -> {
                try { replace(runtime, replacement); }
                catch (Exception error) { throw new java.util.concurrent.CompletionException(error); }
            });
            Thread.sleep(200);
            if (update.isDone()) throw new AssertionError("Update destroyed an in-flight backend");
            release.countDown();
            if (!slow.get(10, TimeUnit.SECONDS).body().equals("completed-one")) throw new AssertionError("Lost in-flight request");
            update.get(20, TimeUnit.SECONDS);
            expectMessage(messages, "update");
            assertResponse(client, base + "/api/chain/1002?q=ok", 200, "chain-two:1002:ok");
            assertResponse(client, base + "/api/annotated", 200, "annotation-two");
            Files.writeString(root.resolve("index.html"), "<html><body>frontend-two</body></html>");
            assertResponse(client, base + "/", 200, "frontend-two");
            if (host.port() != samePort || active.get() != 1) throw new AssertionError("Listener or lifecycle changed");

            candidate = application("failed", active).onStart(() -> { throw new IllegalStateException("expected startup failure"); });
            try {
                replace(runtime, artifacts(root));
                throw new AssertionError("Expected failed update");
            } catch (IllegalStateException expected) {
                if (!expected.getMessage().equals("expected startup failure")) throw expected;
            }
            assertResponse(client, base + "/api/chain/1002?q=ok", 200, "chain-two:1002:ok");
            assertResponse(client, base + "/api/annotated", 200, "annotation-two");
            if (active.get() != 1) throw new AssertionError("Failed update leaked lifecycle resources");
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "done").join();
        } finally {
            runtime.close();
        }
        if (active.get() != 0) throw new AssertionError("Shutdown leaked backend");
        Files.writeString(root.resolve("app.js"), "console.log('production-resource');");
        candidate = application("production", active);
        QinFullstackMain.BuildArtifacts production = artifacts(root);
        production.start();
        try (QinSpringMvcHost host = new QinSpringMvcHost(production, false);
             HttpClient client = HttpClient.newHttpClient()) {
            host.start(0);
            String base = "http://127.0.0.1:" + host.port();
            assertResponse(client, base + "/api/chain/1002?q=ok", 200, "production:1002:ok");
            assertResponse(client, base + "/app.js", 200, "production-resource");
            assertResponse(client, base + "/@qin/version", 404, "not found");
            String html = client.send(HttpRequest.newBuilder(URI.create(base + "/")).build(),
                    HttpResponse.BodyHandlers.ofString()).body();
            if (html.contains("/@qin/dev-client.js")) throw new AssertionError("Production HTML injected HMR");
        } finally {
            production.close();
        }
        if (active.get() != 0) throw new AssertionError("Production shutdown leaked backend");
        System.out.println("QinSpringUnifiedServerSmokeTestMain passed: one Tomcat listener, fluent and Qin annotations, frontend, WebSocket, replacement, in-flight request, rollback, shutdown");
    }

    private static QinHttpApp application(String value, AtomicInteger active) {
        return QinHttpApp.create()
                .get("/api/chain/{id}", request -> QinHttpResponse.text(
                        value + ":" + request.param("id") + ":" + request.queryParam("q")))
                .onStart(() -> {
                    if (active.incrementAndGet() != 1) throw new AssertionError("Duplicate active backend");
                })
                .onClose(active::decrementAndGet);
    }

    private static QinFullstackMain.BuildArtifacts artifacts(Path root) throws Exception {
        Constructor<QinFullstackMain.BuildArtifacts> constructor = QinFullstackMain.BuildArtifacts.class
                .getDeclaredConstructor(Path.class, Path.class, Method.class, Method.class, QinFrontendEsmService.class);
        constructor.setAccessible(true);
        return constructor.newInstance(root, root, QinSpringUnifiedServerSmokeTestMain.class.getMethod("run"),
                QinSpringUnifiedServerSmokeTestMain.class.getMethod("app"), null);
    }

    private static void replace(QinFullstackMain.BuildArtifacts runtime, QinFullstackMain.BuildArtifacts next) throws Exception {
        Method method = QinFullstackMain.BuildArtifacts.class.getDeclaredMethod("updateFrom", QinFullstackMain.BuildArtifacts.class, List.class);
        method.setAccessible(true);
        try { method.invoke(runtime, next, List.of()); }
        catch (InvocationTargetException error) {
            if (error.getCause() instanceof Exception cause) throw cause;
            throw error;
        }
    }

    private static void expectMessage(LinkedBlockingQueue<String> messages, String type) throws Exception {
        String message = messages.poll(10, TimeUnit.SECONDS);
        if (message == null || !message.contains("\"type\":\"" + type + "\"")) {
            throw new AssertionError("Expected WebSocket " + type + ", got " + message);
        }
    }

    private static void assertResponse(HttpClient client, String url, int status, String body) throws Exception {
        var response = client.send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != status || !response.body().contains(body)) {
            throw new AssertionError(url + " expected " + status + "/" + body + ", got " + response.statusCode() + "/" + response.body());
        }
    }
}
