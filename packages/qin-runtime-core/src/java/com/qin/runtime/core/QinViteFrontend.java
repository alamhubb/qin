package com.qin.runtime.core;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.websocket.CloseReason;
import jakarta.websocket.Session;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Owns a Vite tool worker. HTTP and WebSocket requests cross stdio, with no Node listener. */
final class QinViteFrontend implements AutoCloseable {
    private static final Gson JSON = new Gson();
    private static final Set<String> HOP_HEADERS = Set.of("connection", "transfer-encoding", "keep-alive", "upgrade", "content-length");
    private final Path projectRoot;
    private final Process process;
    private final BufferedWriter input;
    private final AtomicLong sequence = new AtomicLong();
    private final Map<Long, CompletableFuture<JsonObject>> pending = new ConcurrentHashMap<>();
    private final Map<String, BrowserConnection> browsers = new ConcurrentHashMap<>();
    private final java.util.concurrent.ExecutorService compiler = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().daemon().name("qin-vite-compiler").factory());
    private volatile boolean closed;
    private String hmrPath;

    static QinViteFrontend start(Path root, Path entry, Path staticRoot, Path outputRoot, boolean dev) throws Exception {
        QinViteFrontend frontend = new QinViteFrontend(root);
        try {
            JsonObject init = new JsonObject();
            init.addProperty("action", "init");
            init.addProperty("projectRoot", root.toAbsolutePath().toString());
            init.addProperty("entry", entry.toAbsolutePath().toString());
            init.addProperty("staticRoot", staticRoot.toAbsolutePath().toString());
            init.addProperty("outputRoot", outputRoot.toAbsolutePath().toString());
            init.addProperty("browserRuntime", QinFrontendEsmService.qinFrontendRuntimeModule());
            init.addProperty("dev", dev);
            JsonObject result = frontend.call(init);
            frontend.hmrPath = result.has("hmrPath") ? result.get("hmrPath").getAsString() : "/@qin/hmr";
            System.out.println("[qin] Vite " + result.get("version").getAsString() + (dev ? " compiler worker ready (Tomcat transport)" : " production build finished"));
            return frontend;
        } catch (Exception | Error failure) {
            frontend.close();
            throw failure;
        }
    }

    private QinViteFrontend(Path root) throws Exception {
        projectRoot = root;
        Path worker = workerPath();
        installToolDependencies(worker.getParent());
        String node = System.getenv().getOrDefault("QIN_NODE", "node");
        process = new ProcessBuilder(node, worker.toString()).directory(root.toFile())
                .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        input = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
        Thread.ofPlatform().daemon().name("qin-vite-protocol").start(this::readMessages);
    }

    private static Path workerPath() throws Exception {
        String configured = System.getProperty("qin.vite.worker");
        if (configured != null) return Path.of(configured).toAbsolutePath();
        Path location = Path.of(QinViteFrontend.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path developmentResources = null;
        for (Path directory = location; directory != null && developmentResources == null; directory = directory.getParent()) {
            for (String relative : List.of("src/main/resources/com/qin/runtime/core/vite/worker.mjs",
                    "packages/qin-runtime-core/src/main/resources/com/qin/runtime/core/vite/worker.mjs")) {
                Path candidate = directory.resolve(relative);
                if (Files.isRegularFile(candidate)) {
                    developmentResources = candidate.getParent();
                    break;
                }
            }
        }
        String resourceRoot = "/com/qin/runtime/core/vite/";
        var files = new java.util.LinkedHashMap<String, byte[]>();
        var digest = MessageDigest.getInstance("SHA-256");
        for (String name : List.of("worker.mjs", "package.json", "package-lock.json", "ovs-runtime.mjs")) {
            try (var stream = developmentResources == null
                    ? QinViteFrontend.class.getResourceAsStream(resourceRoot + name)
                    : Files.newInputStream(developmentResources.resolve(name))) {
                if (stream == null) throw new IOException("Qin Vite tool resources are missing: " + name);
                byte[] bytes = stream.readAllBytes();
                files.put(name, bytes);
                digest.update(bytes);
            }
        }
        Path tools = Path.of(System.getProperty("user.home"), ".qin", "toolchains", "vite", HexFormat.of().formatHex(digest.digest()));
        Files.createDirectories(tools);
        for (var file : files.entrySet()) {
            Path target = tools.resolve(file.getKey());
            if (!Files.isRegularFile(target) || !java.util.Arrays.equals(Files.readAllBytes(target), file.getValue())) {
                Files.write(target, file.getValue());
            }
        }
        return tools.resolve("worker.mjs");
    }

    private static synchronized void installToolDependencies(Path directory) throws Exception {
        try (var channel = FileChannel.open(directory.resolve(".install.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var lock = channel.lock()) {
            String fingerprint = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(Files.readAllBytes(directory.resolve("package-lock.json"))));
            Path stamp = directory.resolve("node_modules/.qin-toolchain-stamp");
            if (Files.isRegularFile(stamp) && Files.readString(stamp).equals(fingerprint)
                    && Files.isRegularFile(directory.resolve("node_modules/vite/package.json"))) return;
            System.out.println("[qin] Installing locked Vite compiler tools...");
            boolean windows = System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT).contains("win");
            List<String> command = windows
                    ? List.of("cmd.exe", "/d", "/c", "npm ci --no-audit --no-fund")
                    : List.of("npm", "ci", "--no-audit", "--no-fund");
            Process install = new ProcessBuilder(command).directory(directory.toFile()).inheritIO().start();
            if (install.waitFor() != 0) throw new IOException("Cannot install the Vite compiler tools in " + directory);
            Files.writeString(stamp, fingerprint, StandardCharsets.UTF_8);
        }
    }

    ServerResponse handle(ServerRequest request) throws Exception {
        JsonObject message = message("http");
        message.addProperty("method", request.method().name());
        message.addProperty("url", request.uri().getRawPath() + (request.uri().getRawQuery() == null ? "" : "?" + request.uri().getRawQuery()));
        JsonObject headers = new JsonObject();
        request.headers().asHttpHeaders().forEach((name, values) -> {
            if (!HOP_HEADERS.contains(name.toLowerCase(java.util.Locale.ROOT))) headers.addProperty(name, String.join(", ", values));
        });
        message.add("headers", headers);
        message.addProperty("body", Base64.getEncoder().encodeToString(request.servletRequest().getInputStream().readAllBytes()));
        JsonObject result = call(message);
        var response = ServerResponse.status(result.get("status").getAsInt());
        for (var header : result.getAsJsonObject("headers").entrySet()) {
            if (HOP_HEADERS.contains(header.getKey().toLowerCase(java.util.Locale.ROOT))) continue;
            JsonElement value = header.getValue();
            if (value.isJsonArray()) {
                for (JsonElement item : value.getAsJsonArray()) response.header(header.getKey(), item.getAsString());
            } else response.header(header.getKey(), value.getAsString());
        }
        return response.body(Base64.getDecoder().decode(result.get("body").getAsString()));
    }

    String hmrPath() { return hmrPath; }

    void openWebSocket(Session session) throws Exception {
        List<String> tokens = session.getRequestParameterMap().getOrDefault("token", List.of());
        if (tokens.size() != 1 || tokens.getFirst().isBlank()) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Invalid Vite WebSocket token"));
            return;
        }
        browsers.put(session.getId(), new BrowserConnection(session));
        session.addMessageHandler(String.class, text -> notifySocket("ws-message", session.getId(), text));
        JsonObject message = message("ws-open");
        message.addProperty("session", session.getId());
        message.addProperty("token", tokens.getFirst());
        try { call(message); }
        catch (Exception failure) { closeWebSocket(session); throw failure; }
    }

    void closeWebSocket(Session session) {
        browsers.remove(session.getId());
        notifySocket("ws-close", session.getId(), "");
    }

    void backendUpdated() { notifySocket("backend-updated", "", ""); }

    void reconfigure(Path entry, Path staticRoot) throws Exception {
        JsonObject request = message("reconfigure");
        request.addProperty("entry", entry.toString());
        request.addProperty("staticRoot", staticRoot.toString());
        call(request);
    }

    private void notifySocket(String action, String session, String data) {
        if (closed) return;
        JsonObject message = message(action);
        message.addProperty("session", session);
        message.addProperty("data", data);
        message.addProperty("id", 0);
        try { write(message); }
        catch (IOException failure) { failPending(failure); }
    }

    private static JsonObject message(String action) {
        JsonObject message = new JsonObject();
        message.addProperty("action", action);
        return message;
    }

    private JsonObject call(JsonObject message) throws Exception {
        if (closed || !process.isAlive()) throw new IOException("The Vite compiler worker is stopped");
        long id = sequence.incrementAndGet();
        var future = new CompletableFuture<JsonObject>();
        pending.put(id, future);
        message.addProperty("id", id);
        try {
            write(message);
            return future.get();
        } catch (ExecutionException failure) {
            Throwable cause = failure.getCause();
            throw new IOException("Vite compiler request failed" + (cause != null && cause.getMessage() != null ? ": " + cause.getMessage() : ""), cause);
        } finally { pending.remove(id); }
    }

    private synchronized void write(JsonObject message) throws IOException {
        input.write(JSON.toJson(message));
        input.newLine();
        input.flush();
    }

    private void readMessages() {
        try (var output = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = output.readLine()) != null) {
                if (!line.startsWith("@qin-vite ")) {
                    if (!line.isBlank()) System.err.println(line);
                    continue;
                }
                JsonObject message = JsonParser.parseString(line.substring("@qin-vite ".length())).getAsJsonObject();
                if (message.has("event")) {
                    if (message.get("event").getAsString().equals("compile")) compiler.submit(() -> compile(message));
                    else onWebSocketEvent(message);
                } else if (message.has("id") && !message.get("id").isJsonNull()) {
                    var future = pending.get(message.get("id").getAsLong());
                    if (future == null) continue;
                    if (message.has("error")) future.completeExceptionally(new IOException(message.get("error").getAsString()));
                    else future.complete(message.getAsJsonObject("result"));
                }
            }
            failPending(new IOException("Vite compiler worker exited"));
        } catch (Exception failure) { failPending(failure); }
    }

    private void compile(JsonObject request) {
        JsonObject response = message("compiled");
        response.add("id", request.get("id"));
        try {
            response.add("result", QinViteCompiler.compile(projectRoot, Path.of(request.get("file").getAsString()), request.get("source").getAsString()));
        } catch (Exception failure) {
            response.addProperty("error", failure.toString());
        }
        try { write(response); }
        catch (IOException failure) { failPending(failure); }
    }

    private void onWebSocketEvent(JsonObject message) {
        BrowserConnection connection = browsers.get(message.get("session").getAsString());
        if (connection == null) return;
        String event = message.get("event").getAsString();
        if (event.equals("ws-message")) connection.send(message.get("data").getAsString());
        else connection.close();
    }

    private void failPending(Exception failure) {
        pending.values().forEach(future -> future.completeExceptionally(failure));
        browsers.values().forEach(BrowserConnection::close);
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        browsers.values().forEach(BrowserConnection::close);
        browsers.clear();
        try { input.close(); }
        catch (IOException ignored) { /* The worker may already have exited. */ }
        try {
            if (!process.waitFor(5, TimeUnit.SECONDS)) process.destroy();
            if (!process.waitFor(5, TimeUnit.SECONDS)) process.destroyForcibly();
        } catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); process.destroyForcibly(); }
        compiler.shutdownNow();
        failPending(new IOException("Vite frontend closed"));
    }

    private static final class BrowserConnection {
        private final Session session;
        private final ConcurrentLinkedQueue<String> messages = new ConcurrentLinkedQueue<>();
        private boolean sending;

        private BrowserConnection(Session session) { this.session = session; }

        private synchronized void send(String message) {
            messages.add(message);
            if (!sending) sendNext();
        }

        private synchronized void sendNext() {
            String next = messages.poll();
            sending = next != null;
            if (!sending || !session.isOpen()) return;
            session.getAsyncRemote().sendText(next, result -> {
                if (result.isOK()) sendNext();
                else close();
            });
        }

        private void close() {
            messages.clear();
            try { session.close(); }
            catch (IOException ignored) { /* Continue cleaning up other browser sessions. */ }
        }
    }
}
