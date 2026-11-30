package com.qin.runtime.core;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Exercises the real Vite worker and Java source compiler through one Tomcat listener. */
public final class QinViteFrontendSmokeTestMain {
    private static final QinHttpApp APP = QinHttpApp.create().get("/api/value", request -> QinHttpResponse.json("{\"value\":1}"));

    public static QinHttpApp app() { return APP; }
    public static Object run() { return 1; }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-vite-frontend-");
        Path app = Files.createDirectories(root.resolve("app"));
        Files.writeString(root.resolve("qin.config.js"), """
                export default {
                    name: 'vite-smoke',
                    vite: { define: { __QIN_CONFIG_CHECK__: '"config-one"' } },
                    plugins: [{ name: 'qin-smoke-middleware', configureServer(server) {
                        server.middlewares.use('/plugin-check', (request, response) => response.end('plugin-ok:config-one'));
                    } }]
                };
                """);
        Files.writeString(root.resolve(".env"), "VITE_QIN_CHECK=environment-ok\n");
        Files.writeString(app.resolve("index.html"), """
                <!doctype html><html><body><div id="app"></div><script src="/app.js"></script></body></html>
                """);
        Files.writeString(app.resolve("main.qin"), """
                import { createApp } from 'vue';
                import Panel from './Panel.vue';
                import './styles.module.css';
                import data from './data.json';
                import text from './text.txt?raw';
                import { UserController } from '../main/UserController.qin';
                import { readUsers } from './readUsers.qin';
                const value: number = data.value;
                console.log(value, text, import.meta.env.VITE_QIN_CHECK, __QIN_CONFIG_CHECK__, typeof UserController.getAll);
                window.qinReadUsers = () => readUsers();
                createApp(Panel).mount('#app');
                """);
        Files.writeString(app.resolve("Panel.vue"), """
                <script setup>
                import { ref } from 'vue';
                import Widget from './Widget.ovs';
                import Styled from './Styled.vue';
                import { color } from './theme.cssts';
                const count = ref(0);
                </script>
                <template><button :class="color" @click="count++">panel-one {{ count }}</button><Widget /><Styled /></template>
                """);
        Files.writeString(app.resolve("Styled.vue"), """
                <script setup lang="cssts">const style = css { colorBlue };</script>
                <template><p :class="style">vue-style</p></template>
                """);
        Files.writeString(app.resolve("Widget.ovs"), "export default div(class = css { colorRed }) { 'ovs-one' };\n");
        Files.writeString(app.resolve("theme.cssts"), "export const color = css { colorRed };\n");
        Files.writeString(app.resolve("styles.module.css"), ".hello { color: red; }\n");
        Files.writeString(app.resolve("data.json"), "{\"value\":1}\n");
        Files.writeString(app.resolve("text.txt"), "raw-ok\n");
        Files.writeString(app.resolve("probe.qin"), "throw new Error('browser-runtime-only');\n");
        Path controllers = Files.createDirectories(root.resolve("main"));
        Path unifiedEntry = Files.createDirectories(root.resolve("src")).resolve("app.qin");
        Files.writeString(unifiedEntry, """
                import { WebRoot } from 'qin';
                @WebRoot('/api')
                export object App { controllers = []; }
                export const view = 'unified-frontend';
                """);
        Files.writeString(controllers.resolve("UserController.qin"), """
                import { RestController as SpringRest, GetMapping } from 'java:org.springframework.web.bind.annotation';
                @SpringRest
                export class UserController {
                    @GetMapping('/users')
                    getAll() { throw new Error('server-runtime-only'); }
                }
                """);
        Path readUsers = app.resolve("readUsers.qin");
        String directStyle = """
                import { UserController } from '../main/UserController.qin';
                export function readUsers() { return UserController.getAll(); }
                """;
        Files.writeString(readUsers, directStyle);
        Files.writeString(app.resolve("features.ts"), """
                export const values = import.meta.glob('./lazy/*.ts');
                export const load = () => import('./lazy/value.ts');
                """);
        Path lazy = Files.createDirectories(app.resolve("lazy"));
        Files.writeString(lazy.resolve("value.ts"), "export const value: number = 42;\n");
        Path output = root.resolve("build/web");
        try {
            APP.start();
            try (QinViteFrontend vite = QinViteFrontend.start(root, app.resolve("main.qin"), app, output, true);
                 HttpClient client = HttpClient.newHttpClient()) {
                var runtime = new QinDevServer.RuntimeView() {
                    public Path staticRoot() { return app; }
                    public java.lang.reflect.Method currentRunMethod() {
                        try { return QinViteFrontendSmokeTestMain.class.getMethod("run"); }
                        catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
                    }
                    public java.lang.reflect.Method currentHttpAppMethod() {
                        try { return QinViteFrontendSmokeTestMain.class.getMethod("app"); }
                        catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
                    }
                    public QinFrontendEsmService frontendEsmService() { return null; }
                    public QinViteFrontend viteFrontend() { return vite; }
                    public long version() { return 1; }
                };
                try (QinSpringMvcHost host = new QinSpringMvcHost(runtime, true)) {
                    host.start(0);
                    String base = "http://localhost:" + host.port();
                    String html = get(client, base, "/");
                    require(html.contains("/@vite/client") && html.contains("type=\"module\" src=\"/app.js\""),
                            "Vite HTML transform upgrades the legacy bootstrap to a module");
                    String qin = get(client, base, "/main.qin?import");
                    require(!qin.contains(": number") && qin.contains("environment-ok"), "Qin type erasure and Vite environment transform");
                    require(qin.contains("await readUsers()"), "Vite dev emits implicit await across Qin modules");
                    require(get(client, base, "/readUsers.qin?import").contains("await UserController.getAll()"),
                            "Vite dev awaits an annotated controller method");
                    require(get(client, base, "/probe.qin?import").contains("browser-runtime-only"), "Compile frontend without evaluating it");
                    require(get(client, base, "/Widget.ovs?import").contains("__qinDefaultComponent"), "OVS Java compiler");
                    require(get(client, base, "/theme.cssts?import").contains("cssts"), "CSSTS Java compiler");
                    require(get(client, base, "/styles.module.css?import").contains("hello"), "CSS module transform");
                    require(get(client, base, "/data.json?import").contains("export default"), "JSON transform");
                    require(get(client, base, "/text.txt?raw&import").contains("raw-ok"), "Raw resource transform");
                    String features = get(client, base, "/features.ts");
                    require(!features.contains("import.meta.glob") && features.contains("lazy/value.ts"), "Glob and dynamic imports");
                    require(get(client, base, "/api/value").contains("\"value\":1"), "Spring API shares the frontend listener");
                    require(get(client, base, "/@vite/client").contains("createHotContext"), "Real Vite browser client");
                    require(get(client, base, "/plugin-check").equals("plugin-ok:config-one"), "Vite plugin middleware");
                    require(get(client, base, "/Styled.vue").contains("cssts"), "Vue CSSTS script compilation");
                    LinkedBlockingQueue<String> frames = new LinkedBlockingQueue<>();
                    WebSocket socket = connect(client, base, frames);
                    try {
                        awaitFrame(frames, "\"type\":\"connected\"");
                        // Keep separate saves outside the file watcher's event-coalescing window.
                        Thread.sleep(300);
                        Files.writeString(app.resolve("Styled.vue"), Files.readString(app.resolve("Styled.vue")).replace("colorBlue", "colorGreen"));
                        String update = awaitFrame(frames, "\"type\":\"update\"");
                        require(update.contains("qin-style.css"), "Vue CSSTS HMR includes virtual CSS");
                        String atomUrl = "/@id/__x00__" + app.resolve("Styled.vue.script1.cssts").toString().replace('\\', '/')
                                + "?import&qin-atoms.js";
                        require(get(client, base, atomUrl).contains("colorGreen"), "Vue CSSTS HMR refreshes atom bindings");
                        Thread.sleep(300);
                        Files.writeString(readUsers, "export function readUsers() { return []; }\n");
                        awaitFrame(frames, "\"type\":\"full-reload\"");
                        require(!get(client, base, "/main.qin?import").contains("await readUsers()"),
                                "Vite recompiles a caller when a dependency stops suspending");
                        Thread.sleep(300);
                        Files.writeString(readUsers, directStyle);
                        awaitFrame(frames, "\"type\":\"full-reload\"");
                        require(get(client, base, "/main.qin?import").contains("await readUsers()"),
                                "Vite recompiles a caller when a dependency starts suspending");
                        Thread.sleep(300);
                        Files.writeString(root.resolve(".env"), "VITE_QIN_CHECK=environment-updated\n");
                        awaitFrame(frames, "\"type\":\"full-reload\"");
                        require(get(client, base, "/main.qin?import").contains("environment-updated"), "Environment restart updates frontend transforms");
                    } finally { socket.abort(); }
                    String rpc = get(client, base, "/@fs/" + controllers.resolve("UserController.qin").toString().replace('\\', '/') + "?import");
                    require(rpc.contains("/@qin/web-client.js") && rpc.contains("export const UserController")
                                    && !rpc.contains("server-runtime-only") && !rpc.contains("java:")
                                    && !rpc.contains("/users"),
                            "Spring controller imports compile to browser proxies without route paths");
                    String unified = get(client, base, "/@fs/" + unifiedEntry.toString().replace('\\', '/') + "?import");
                    require(unified.contains("unified-frontend") && !unified.contains("export object App"), "Unified entry emits its frontend side");
                    String changedConfig = Files.readString(root.resolve("qin.config.js")).replace("config-one", "config-two");
                    Files.writeString(root.resolve("qin.config.js"), changedConfig);
                    vite.reconfigure(app.resolve("main.qin"), app);
                    require(get(client, base, "/plugin-check").equals("plugin-ok:config-two"), "Updated Vite configuration");
                    Files.writeString(root.resolve("qin.config.js"), "export default { invalid syntax");
                    boolean rejected = false;
                    try { vite.reconfigure(app.resolve("main.qin"), app); }
                    catch (java.io.IOException expected) { rejected = true; }
                    require(rejected, "Invalid Vite configuration must fail");
                    require(get(client, base, "/plugin-check").equals("plugin-ok:config-two"), "Previous frontend survives failed configuration");
                    Files.writeString(root.resolve("qin.config.js"), changedConfig);
                }
            } finally { APP.close(); }
            try (var vite = QinViteFrontend.start(root, app.resolve("main.qin"), app, output, false)) {
                require(Files.readString(output.resolve("index.html")).contains("/assets/"), "Vite production HTML");
                try (var files = Files.walk(output)) {
                    require(files.anyMatch(file -> file.getFileName().toString().matches(".*-[A-Za-z0-9_-]+\\.js")), "Hashed production JavaScript");
                }
            }
            System.out.println("QinViteFrontendSmokeTestMain passed.");
        } finally {
            try (var files = Files.walk(root)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(file);
            }
        }
    }

    private static String get(HttpClient client, String base, String path) throws Exception {
        var response = client.send(HttpRequest.newBuilder(URI.create(base + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        require(response.statusCode() == 200, path + " returned " + response.statusCode() + ": " + response.body());
        return response.body();
    }

    private static WebSocket connect(HttpClient client, String base, LinkedBlockingQueue<String> frames) throws Exception {
        var token = java.util.regex.Pattern.compile("const wsToken = [\"']([^\"']+)[\"']")
                .matcher(get(client, base, "/@vite/client"));
        require(token.find(), "Vite WebSocket token");
        return client.newWebSocketBuilder().subprotocols("vite-hmr").buildAsync(
                URI.create(base.replace("http:", "ws:") + "/@qin/hmr?token=" + token.group(1)), new WebSocket.Listener() {
                    private final StringBuilder text = new StringBuilder();
                    @Override
                    public java.util.concurrent.CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
                        text.append(data);
                        if (last) {
                            frames.add(text.toString());
                            text.setLength(0);
                        }
                        socket.request(1);
                        return null;
                    }
                }).get(10, TimeUnit.SECONDS);
    }

    private static String awaitFrame(LinkedBlockingQueue<String> frames, String expected) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(15);
        while (System.nanoTime() < deadline) {
            String frame = frames.poll(1, TimeUnit.SECONDS);
            if (frame != null && frame.contains(expected)) return frame;
        }
        throw new AssertionError("Missing Vite WebSocket frame " + expected);
    }

    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
