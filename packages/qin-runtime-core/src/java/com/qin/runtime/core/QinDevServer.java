package com.qin.runtime.core;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.web.servlet.function.ServerRequest;

/** Qin fullstack assets and development transforms hosted by one Spring MVC server. */
final class QinDevServer {
    private static final String INDEX_HTML = "index.html";
    private static final String INDEX = "index";

    private QinDevServer() {
    }

    static void serve(RuntimeView runtime, boolean devMode, int port) throws IOException {
        QinSpringMvcHost host = new QinSpringMvcHost(runtime, devMode);
        try {
            runtime.startSpringHost(host, port);
        } catch (Exception error) {
            throw new IOException("Cannot start Qin Spring MVC server", error);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(host::close, "qin-web-shutdown"));
        System.out.println("Qin Spring MVC server started on http://localhost:" + host.port());
        if (devMode) {
            System.out.println("Frontend HMR and backend hot replacement share the same Tomcat listener.");
        }
        try {
            new java.util.concurrent.CountDownLatch(1).await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            host.close();
            throw new IOException("Qin web server interrupted", interrupted);
        }
    }

    static QinHttpResponse frontendResponse(RuntimeView runtime, boolean devMode, ServerRequest request)
            throws Exception {
        String path = request.path();
        if (!"GET".equals(request.method().name())) {
            return QinHttpResponse.methodNotAllowed("GET");
        }
        if ("/api/health".equals(path)) {
            return QinHttpResponse.json("{\"ok\":true}");
        }
        if ("/api/result".equals(path)) {
            try {
                return QinHttpResponse.json(toJson(runtime.currentRunMethod().invoke(null)));
            } catch (Exception error) {
                Throwable root = unwrapInvocationError(error);
                return QinHttpResponse.json(500, "{\"error\":\""
                        + escapeJson(Objects.toString(root.getMessage(), root.getClass().getName())) + "\"}");
            }
        }
        QinFrontendEsmService frontend = runtime.frontendEsmService();
        if (devMode) {
            switch (path) {
                case "/@qin/version":
                    return noStore(QinHttpResponse.text(Long.toString(runtime.version())));
                case "/@qin/dev-client.js":
                    return javascript(devClientScript());
                case "/@qin/plugin-vue-export-helper.js":
                    return javascript(pluginVueExportHelperScript());
                case "/app.js":
                    return frontend == null ? notFound() : javascript(frontend.bootstrapJs());
                default:
                    break;
            }
            if (path.startsWith("/@qin-mod/")) {
                String source = frontend == null ? null
                        : frontend.transpileByRequestPath(frontendModuleRequestPath(request.uri()));
                return source == null ? notFound() : javascript(source);
            }
            if (frontend != null && isPublicFrontendScriptRequest(path)) {
                String source = frontend.transpileByPublicRequestPath(frontendModuleRequestPath(request.uri()));
                if (source != null) {
                    return javascript(source);
                }
            }
        }
        if (path.startsWith("/api/") || path.startsWith("/@qin")) {
            return notFound();
        }
        Path root = runtime.staticRoot().toAbsolutePath().normalize();
        String relative = path.startsWith("/") ? path.substring(1) : path;
        // Reject traversal before the SPA fallback can resolve it to index.html.
        if (!root.resolve(relative).normalize().startsWith(root)) {
            return QinHttpResponse.text(403, "forbidden");
        }
        Path resolved = resolveStaticFile(root, relative).toAbsolutePath().normalize();
        if (!resolved.startsWith(root)) {
            return QinHttpResponse.text(403, "forbidden");
        }
        if (!Files.isRegularFile(resolved)) {
            return notFound();
        }
        byte[] bytes = Files.readAllBytes(resolved);
        if (devMode) {
            bytes = injectDevClientIfNeeded(resolved, bytes);
        }
        QinHttpResponse response = QinHttpResponse.bytes(200, bytes, contentType(resolved));
        return devMode ? noStore(response) : response;
    }

    private static QinHttpResponse javascript(String source) {
        return noStore(QinHttpResponse.text(200, source, "application/javascript; charset=utf-8"));
    }

    private static QinHttpResponse noStore(QinHttpResponse response) {
        return response.header("Cache-Control", "no-store");
    }

    private static QinHttpResponse notFound() {
        return QinHttpResponse.json(404, "{\"error\":\"not found\"}");
    }

    static String frontendModuleRequestPath(URI uri) {
        if (uri == null) {
            return null;
        }
        String path = uri.getPath();
        String query = uri.getRawQuery();
        if (query == null || query.isBlank()) {
            return path;
        }
        return path + "?" + query;
    }

    private static boolean isPublicFrontendScriptRequest(String path) {
        if (path == null) {
            return false;
        }
        String lower = path.toLowerCase();
        return lower.endsWith(".js")
                || lower.endsWith(".mjs")
                || lower.endsWith(".ts")
                || lower.endsWith(".qin")
                || lower.endsWith(".vue")
                || lower.endsWith(".ovs");
    }

    private static Path resolveStaticFile(Path webRoot, String relativePath) {
        String normalized = relativePath == null ? "" : relativePath.trim();
        if (normalized.isEmpty() || "/".equals(normalized)) {
            return resolveIndexFile(webRoot);
        }

        String clean = normalized.startsWith("/") ? normalized.substring(1) : normalized;
        if (clean.isEmpty() || INDEX.equals(clean)) {
            return resolveIndexFile(webRoot);
        }

        Path direct = webRoot.resolve(clean).normalize();
        if (Files.exists(direct) && !Files.isDirectory(direct)) {
            return direct;
        }
        Path publicFile = webRoot.resolve("public").resolve(clean).normalize();
        if (Files.exists(publicFile) && !Files.isDirectory(publicFile)) {
            return publicFile;
        }
        if (Files.isDirectory(direct)) {
            Path dirIndex = resolveIndexFile(direct);
            if (Files.exists(dirIndex)) {
                return dirIndex;
            }
        }

        if (!clean.contains(".")) {
            Path html = webRoot.resolve(clean + ".html").normalize();
            if (Files.exists(html) && !Files.isDirectory(html)) {
                return html;
            }
        }

        return resolveIndexFile(webRoot);
    }

    private static Path resolveIndexFile(Path root) {
        Path indexHtml = root.resolve(INDEX_HTML).normalize();
        if (Files.exists(indexHtml) && !Files.isDirectory(indexHtml)) {
            return indexHtml;
        }

        Path index = root.resolve(INDEX).normalize();
        if (Files.exists(index) && !Files.isDirectory(index)) {
            return index;
        }

        return indexHtml;
    }

    private static String contentType(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        if (name.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (name.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        if (name.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (name.endsWith(".json")) {
            return "application/json; charset=utf-8";
        }
        if (name.endsWith(".svg")) {
            return "image/svg+xml";
        }
        if (name.endsWith(".png")) {
            return "image/png";
        }
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (name.endsWith(".gif")) {
            return "image/gif";
        }
        if (name.endsWith(".webp")) {
            return "image/webp";
        }
        if (name.endsWith(".ico")) {
            return "image/x-icon";
        }
        return "application/octet-stream";
    }

    @SuppressWarnings("unchecked")
    private static String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof String s) {
            return "\"" + escapeJson(s) + "\"";
        }
        if (value instanceof Map<?, ?> map) {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : ((Map<Object, Object>) map).entrySet()) {
                if (!first) {
                    sb.append(",");
                }
                first = false;
                sb.append("\"").append(escapeJson(String.valueOf(entry.getKey()))).append("\":")
                        .append(toJson(entry.getValue()));
            }
            sb.append("}");
            return sb.toString();
        }
        if (value instanceof Iterable<?> iterable) {
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            boolean first = true;
            for (Object item : iterable) {
                if (!first) {
                    sb.append(",");
                }
                first = false;
                sb.append(toJson(item));
            }
            sb.append("]");
            return sb.toString();
        }
        return "\"" + escapeJson(String.valueOf(value)) + "\"";
    }

    private static String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static Throwable unwrapInvocationError(Throwable error) {
        Throwable current = error;
        while (current instanceof InvocationTargetException invocationTargetException
                && invocationTargetException.getCause() != null) {
            current = invocationTargetException.getCause();
        }
        return current;
    }

    private static byte[] injectDevClientIfNeeded(Path file, byte[] bytes) {
        String name = file.getFileName().toString().toLowerCase();
        if (!name.endsWith(".html") && !name.equals("index")) {
            return bytes;
        }

        String html = new String(bytes, StandardCharsets.UTF_8);
        if (html.contains("/@qin/dev-client.js")) {
            return bytes;
        }

        String scriptTag = "\n<script type=\"module\" src=\"/@qin/dev-client.js\"></script>\n";
        int bodyClose = html.toLowerCase().lastIndexOf("</body>");
        String withClient = bodyClose >= 0
                ? html.substring(0, bodyClose) + scriptTag + html.substring(bodyClose)
                : html + scriptTag;
        return withClient.getBytes(StandardCharsets.UTF_8);
    }

    private static String devClientScript() {
        return """
                const POLL_INTERVAL = 1000;
                const hotCallbacks = new Map();
                const hotData = new Map();
                const hotEventCallbacks = new Map();
                let currentVersion = null;
                let entryModuleUrl = null;

                export function createHotContext(ownerPath) {
                  const normalizedOwnerPath = stripQinHmr(ownerPath);
                  const data = hotData.get(normalizedOwnerPath) || {};
                  hotData.set(normalizedOwnerPath, data);
                  return {
                    data,
                    accept(callback) {
                      hotCallbacks.set(normalizedOwnerPath, typeof callback === 'function' ? callback : null);
                    },
                    dispose(callback) {
                      if (typeof callback === 'function') callback(data);
                    },
                    on(event, callback) {
                      if (typeof callback !== 'function') return;
                      const key = String(event || '');
                      const callbacks = hotEventCallbacks.get(key) || [];
                      callbacks.push(callback);
                      hotEventCallbacks.set(key, callbacks);
                    },
                    invalidate(message) {
                      console.warn('[Qin HMR] invalidated', normalizedOwnerPath, message || '');
                      window.location.reload();
                    }
                  };
                }

                async function fetchVersion() {
                  const response = await fetch('/@qin/version?ts=' + Date.now(), { cache: 'no-store' });
                  if (!response.ok) return null;
                  return (await response.text()).trim();
                }

                async function fetchEntryModuleUrl() {
                  const response = await fetch('/app.js?ts=' + Date.now(), { cache: 'no-store' });
                  if (!response.ok) return null;
                  const source = await response.text();
                  const match = source.match(/import\\s*["']([^"']+)["']/);
                  return match ? match[1] : null;
                }

                function withQinHmr(url, version) {
                  const separator = url.includes('?') ? '&' : '?';
                  return url + separator + 'qin-hmr=' + encodeURIComponent(version);
                }

                function stripQinHmr(url) {
                  return url
                    .replace(/[?&]qin-hmr=[^&]+/g, '')
                    .replace(/[?&]$/, '');
                }

                async function importIfAvailable(url) {
                  try {
                    return await import(url);
                  } catch (error) {
                    if (String(error && error.message || error).includes('not found')) return null;
                    throw error;
                  }
                }

                async function applyQinHmr(nextVersion) {
                  entryModuleUrl = entryModuleUrl || await fetchEntryModuleUrl();
                  if (!entryModuleUrl) {
                    window.location.reload();
                    return;
                  }
                  try {
                    const module = await import(withQinHmr(entryModuleUrl, nextVersion));
                    await importIfAvailable(withQinHmr('/@qin-mod/__virtual/cssts.css.js', nextVersion));
                    const callback = hotCallbacks.get(stripQinHmr(entryModuleUrl));
                    if (typeof callback === 'function') {
                      callback(module);
                      console.info('[Qin HMR] accepted', entryModuleUrl);
                      return;
                    }
                    if (module && typeof module.__qinMountVue === 'function') {
                      module.__qinMountVue();
                      console.info('[Qin HMR] updated', entryModuleUrl);
                      return;
                    }
                    window.location.reload();
                  } catch (error) {
                    console.warn('[Qin HMR] update failed, reloading page', error);
                    window.location.reload();
                  }
                }

                function handleVersion(next) {
                  if (!next) return;
                  if (currentVersion === null) {
                    currentVersion = String(next);
                    return;
                  }
                  if (String(next) !== currentVersion) {
                    currentVersion = String(next);
                    const callbacks = hotEventCallbacks.get('file-changed') || [];
                    for (const callback of callbacks) {
                      try { callback({ file: entryModuleUrl || '' }); } catch (_) {}
                    }
                    applyQinHmr(currentVersion);
                  }
                }

                async function tick() {
                  try {
                    const next = await fetchVersion();
                    handleVersion(next);
                  } catch (_) {
                    // keep polling
                  }
                }

                function startPollingFallback() {
                  setInterval(tick, POLL_INTERVAL);
                  tick();
                }

                function connectWebSocket() {
                  try {
                    const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
                    const socket = new WebSocket(protocol + '//' + location.host + '/@qin/hmr');
                    socket.addEventListener('open', () => console.info('[Qin HMR] websocket connected'));
                    socket.addEventListener('message', event => {
                      try {
                        const payload = JSON.parse(event.data);
                        if (payload && payload.type === 'connected') {
                          handleVersion(payload.version);
                        } else if (payload && payload.type === 'update') {
                          handleVersion(payload.version);
                        } else if (payload && payload.type === 'custom') {
                          const callbacks = hotEventCallbacks.get(String(payload.event || '')) || [];
                          for (const callback of callbacks) {
                            try { callback(payload.data); } catch (_) {}
                          }
                        } else if (payload && payload.type === 'full-reload') {
                          window.location.reload();
                        }
                      } catch (error) {
                        console.warn('[Qin HMR] invalid websocket payload', error);
                      }
                    });
                    socket.addEventListener('close', startPollingFallback);
                    socket.addEventListener('error', startPollingFallback);
                  } catch (_) {
                    startPollingFallback();
                  }
                }

                connectWebSocket();
                """;
    }

    private static String pluginVueExportHelperScript() {
        return """
                export default function _export_sfc(component, props) {
                  for (const [key, value] of props || []) {
                    component[key] = value;
                  }
                  return component;
                }
                """;
    }

    interface RuntimeView {
        Path staticRoot();

        Method currentRunMethod();

        default void startSpringHost(QinSpringMvcHost host, int port) throws Exception {
            host.start(port);
        }

        default Method currentHttpAppMethod() {
            return null;
        }

        default QinHttpResponse handleHttpRequest(QinHttpRequest request) throws Exception {
            Method method = currentHttpAppMethod();
            Object app = method == null ? null : method.invoke(null);
            if (app == null) {
                return null;
            }
            if (!(app instanceof QinHttpApp qinHttpApp)) {
                throw new IllegalStateException("Backend app() must return QinHttpApp");
            }
            return qinHttpApp.handle(request);
        }

        default void attachSpringHost(QinSpringMvcHost host) throws Exception {
            Method method = currentHttpAppMethod();
            QinHttpApp app = method == null ? null : (QinHttpApp) method.invoke(null);
            if (app != null) {
                app.attachSpringHost(host);
            }
        }

        default void serviceHttpRequest(jakarta.servlet.http.HttpServletRequest request,
                                        jakarta.servlet.http.HttpServletResponse response,
                                        QinSpringMvcHost host) throws Exception {
            Method method = currentHttpAppMethod();
            host.service(method == null ? null : (QinHttpApp) method.invoke(null), request, response);
        }

        QinFrontendEsmService frontendEsmService();

        default QinViteFrontend viteFrontend() {
            return null;
        }

        long version();

        default List<String> consumeHmrMessages() {
            return List.of();
        }
    }
}
