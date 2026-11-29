package com.qin.runtime.core;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** File-watcher regression through the ordinary fullstack entry, with actual Qin sources. */
public final class QinFullstackSpringHotUpdateSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-spring-hot-update-");
        Files.createDirectories(root.resolve("main"));
        Files.createDirectories(root.resolve("app"));
        Files.writeString(root.resolve("qin.config.js"), """
                export default {
                    name: "qin-spring-hot-update",
                    backend: { entry: "main/main.qin" },
                    frontend: { srcDir: "app", entry: "main.qin", staticDir: "app" },
                    dependencies: { "com.qin:qin-runtime-core": "0.1.0", "com.qin:qin-web": "0.1.0" }
                }
                """);
        String backend = """
                import { QinWeb } from "java:com.qin.web";
                import { HelloController } from "./HelloController.qin";
                import { JavaHelloController } from "java:test";
                export const app = QinWeb.create().component(HelloController).component(JavaHelloController)
                    .get("/api/chain").success(() => ({ message: "chain-one" })).toHttpApp();
                """;
        String controller = """
                import { RestController, GetMapping } from "java:org.springframework.web.bind.annotation";
                @RestController
                export class HelloController {
                    @GetMapping("/api/annotation")
                    hello() { return "annotation-one"; }
                }
                """;
        Files.writeString(root.resolve("main/main.qin"), backend);
        Files.writeString(root.resolve("main/HelloController.qin"), controller);
        Path javaController = root.resolve("main/JavaHelloController.java");
        String javaSource = """
                package test;
                @org.springframework.web.bind.annotation.RestController
                public class JavaHelloController {
                    @org.springframework.web.bind.annotation.GetMapping("/api/java")
                    public String hello() { return "java-one"; }
                }
                """;
        Files.writeString(javaController, javaSource);
        Files.writeString(root.resolve("app/main.qin"), "document.body.dataset.version = 'frontend-one';");
        Files.writeString(root.resolve("app/index.html"), "<html><body><script type=\"module\" src=\"/app.js\"></script></body></html>");
        Path log = root.resolve("server.log");
        int port;
        try (java.net.ServerSocket reservation = new java.net.ServerSocket(0)) {
            port = reservation.getLocalPort();
        }
        Process process = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin/java").toString(), "-Xmx2g", "-XX:TieredStopAtLevel=1",
                "-cp", System.getProperty("java.class.path"), QinFullstackMain.class.getName(),
                "--root", root.toString(), "--port", Integer.toString(port), "--dev")
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        HttpClient client = HttpClient.newHttpClient();
        WebSocket socket = null;
        try {
            String base = waitForAddress(process, log);
            waitForBody(client, base + "/api/chain", "chain-one", process);
            waitForBody(client, base + "/api/annotation", "annotation-one", process);
            waitForBody(client, base + "/api/java", "java-one", process);
            String bootstrap = get(client, base + "/app.js");
            var moduleMatch = java.util.regex.Pattern.compile("import\\s*[\"']([^\"']+)[\"']").matcher(bootstrap);
            if (!moduleMatch.find()) throw new AssertionError("Frontend entry missing from bootstrap");
            String module = base + moduleMatch.group(1);
            waitForBody(client, module, "frontend-one", process);
            var tokenMatch = java.util.regex.Pattern.compile("const wsToken = [\"']([^\"']+)[\"']")
                    .matcher(get(client, base + "/@vite/client"));
            if (!tokenMatch.find()) throw new AssertionError("Vite WebSocket token missing");
            LinkedBlockingQueue<String> messages = new LinkedBlockingQueue<>();
            socket = client.newWebSocketBuilder().subprotocols("vite-hmr").buildAsync(
                    URI.create(base.replace("http:", "ws:") + "/@qin/hmr?token=" + tokenMatch.group(1)), new WebSocket.Listener() {
                        private final StringBuilder buffer = new StringBuilder();
                        @Override
                        public java.util.concurrent.CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                            buffer.append(data);
                            if (last) {
                                messages.add(buffer.toString());
                                buffer.setLength(0);
                            }
                            ws.request(1);
                            return null;
                        }
                    }).get(10, TimeUnit.SECONDS);
            expectMessage(messages, "connected");
            Files.writeString(root.resolve("app/main.qin"), "document.body.dataset.version = 'frontend-two';");
            waitForBody(client, module, "frontend-two", process);
            expectMessage(messages, "full-reload");
            Files.writeString(root.resolve("main/main.qin"), backend.replace("chain-one", "chain-two"));
            waitForBody(client, base + "/api/chain", "chain-two", process);
            expectMessage(messages, "full-reload");
            Files.writeString(root.resolve("main/HelloController.qin"), controller.replace("annotation-one", "annotation-two"));
            waitForBody(client, base + "/api/annotation", "annotation-two", process);
            expectMessage(messages, "full-reload");

            Files.writeString(javaController, javaSource.replace("java-one", "java-two"));
            waitForBody(client, base + "/api/java", "java-two", process);
            expectMessage(messages, "full-reload");

            Files.writeString(root.resolve("main/main.qin"), "const = ;");
            waitForLog(process, log, "[dev] rebuild failed:");
            waitForBody(client, base + "/api/chain", "chain-two", process);
            waitForBody(client, base + "/api/annotation", "annotation-two", process);
            Files.writeString(root.resolve("main/main.qin"), backend.replace("chain-one", "chain-three"));
            waitForBody(client, base + "/api/chain", "chain-three", process);
            expectMessage(messages, "full-reload");
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "done").join();
            System.out.println("QinFullstackSpringHotUpdateSmokeTestMain passed: Qin frontend, fluent and Qin/Java annotation saves, HMR frames, failed compile recovery, stable server PID and port");
        } finally {
            if (socket != null) socket.abort();
            client.shutdownNow();
            process.destroy();
            if (!process.waitFor(15, TimeUnit.SECONDS)) process.destroyForcibly().waitFor();
        }
    }

    private static String waitForAddress(Process process, Path log) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(90).toNanos();
        var pattern = java.util.regex.Pattern.compile("Tomcat started on port (\\d+)");
        while (System.nanoTime() < deadline) {
            requireAlive(process, log);
            var match = pattern.matcher(Files.readString(log));
            if (match.find()) return "http://127.0.0.1:" + match.group(1);
            Thread.sleep(100);
        }
        throw new AssertionError("Server did not start. Log " + log);
    }

    private static void waitForLog(Process process, Path log, String value) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos();
        while (System.nanoTime() < deadline) {
            requireAlive(process, log);
            if (Files.readString(log).contains(value)) return;
            Thread.sleep(100);
        }
        throw new AssertionError("Missing " + value + ". Log " + log);
    }

    private static void waitForBody(HttpClient client, String url, String value, Process process) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos();
        String last = "";
        while (System.nanoTime() < deadline) {
            if (!process.isAlive()) throw new AssertionError("Server exited during source update");
            last = get(client, url);
            if (last.contains(value)) return;
            Thread.sleep(150);
        }
        throw new AssertionError(url + " missing " + value + ", got " + last);
    }

    private static String get(HttpClient client, String url) throws Exception {
        var response = client.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new AssertionError(url + " returned " + response.statusCode());
        return response.body();
    }

    private static void requireAlive(Process process, Path log) {
        if (!process.isAlive()) throw new AssertionError("Server exited " + process.exitValue() + ". Log " + log);
    }

    private static void expectMessage(LinkedBlockingQueue<String> messages, String type) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
        String message = null;
        while (System.nanoTime() < deadline) {
            message = messages.poll(1, TimeUnit.SECONDS);
            if (message != null && message.contains("\"type\":\"" + type + "\"")) return;
        }
        throw new AssertionError("Expected WebSocket " + type + ", last frame " + message);
    }
}
