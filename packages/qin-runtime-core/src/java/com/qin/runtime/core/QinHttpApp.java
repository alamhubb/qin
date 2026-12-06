package com.qin.runtime.core;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

public final class QinHttpApp implements AutoCloseable {
    private final List<Route> routes = new ArrayList<>();
    private final List<Class<?>> springComponents = new ArrayList<>();
    private final Map<String, Object> pluginProperties = new LinkedHashMap<>();
    private QinSpringMvcHost springHost;
    private QinSpringMvcApplication springApplication;
    private final List<LifecycleHook> startHooks = new ArrayList<>();
    private final List<LifecycleHook> closeHooks = new ArrayList<>();
    private boolean started;
    private boolean springBoot;

    public static QinHttpApp create() {
        return new QinHttpApp();
    }

    /** Describes the app whose primary source and server are provided by the Qin launcher. */
    public static QinHttpApp springBoot() {
        QinHttpApp app = create();
        app.springBoot = true;
        return app;
    }

    boolean usesSpringBoot() {
        return springBoot;
    }

    public synchronized QinHttpApp onStart(LifecycleHook hook) {
        if (started) {
            throw new IllegalStateException("Register lifecycle hooks before starting the application");
        }
        startHooks.add(Objects.requireNonNull(hook, "hook"));
        return this;
    }

    public synchronized QinHttpApp onClose(LifecycleHook hook) {
        if (started) {
            throw new IllegalStateException("Register lifecycle hooks before starting the application");
        }
        closeHooks.add(Objects.requireNonNull(hook, "hook"));
        return this;
    }

    public synchronized void start() throws Exception {
        if (started) {
            return;
        }
        started = true;
        try {
            if (springHost != null && springApplication == null) {
                springApplication = springHost.createApplication(this);
            }
            for (LifecycleHook hook : startHooks) {
                hook.run();
            }
        } catch (Exception | Error failure) {
            try {
                close();
            } catch (Exception | Error cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    @Override
    public synchronized void close() throws Exception {
        if (!started) {
            return;
        }
        started = false;
        Throwable failure = null;
        for (int index = closeHooks.size() - 1; index >= 0; index--) {
            try {
                closeHooks.get(index).run();
            } catch (Exception | Error cleanupFailure) {
                if (failure == null) {
                    failure = cleanupFailure;
                } else {
                    failure.addSuppressed(cleanupFailure);
                }
            }
        }
        if (springApplication != null) {
            try {
                springApplication.close();
            } catch (Exception | Error cleanupFailure) {
                if (failure == null) {
                    failure = cleanupFailure;
                } else {
                    failure.addSuppressed(cleanupFailure);
                }
            } finally {
                springApplication = null;
            }
        }
        if (failure instanceof Exception exception) {
            throw exception;
        }
        if (failure instanceof Error error) {
            throw error;
        }
    }

    public QinHttpApp get(String path, QinHttpHandler handler) {
        return route("GET", path, handler);
    }

    public QinHttpApp post(String path, QinHttpHandler handler) {
        return route("POST", path, handler);
    }

    public QinHttpApp put(String path, QinHttpHandler handler) {
        return route("PUT", path, handler);
    }

    public QinHttpApp delete(String path, QinHttpHandler handler) {
        return route("DELETE", path, handler);
    }

    public QinHttpApp route(String method, String path, QinHttpHandler handler) {
        routes.add(new Route(normalizeMethod(method), normalizePath(path), Objects.requireNonNull(handler, "handler")));
        return this;
    }

    /** Registers Spring controllers, services, or configuration classes in this backend generation. */
    public QinHttpApp component(Class<?> component) {
        springComponents.add(Objects.requireNonNull(component, "component"));
        return this;
    }

    /** Registers a plugin object (providing components()/properties()) or a Spring component class. */
    public QinHttpApp use(Object plugin) {
        if (plugin == null || Boolean.FALSE.equals(plugin)) {
            return this;
        }
        if (plugin instanceof Class<?> componentClass) {
            return component(componentClass);
        }
        boolean matched = false;
        try {
            var componentsMethod = plugin.getClass().getMethod("components");
            Object result = componentsMethod.invoke(plugin);
            if (result instanceof Iterable<?> items) {
                for (Object item : items) {
                    if (item instanceof Class<?> componentClass) {
                        component(componentClass);
                    }
                }
                matched = true;
            } else if (result instanceof Class<?>[] array) {
                for (Class<?> componentClass : array) {
                    component(componentClass);
                }
                matched = true;
            }
        } catch (NoSuchMethodException ignored) {
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Failed to read components() from plugin " + plugin.getClass().getName(), failure);
        }
        try {
            var propertiesMethod = plugin.getClass().getMethod("properties");
            Object result = propertiesMethod.invoke(plugin);
            if (result instanceof Map<?, ?> props) {
                for (Map.Entry<?, ?> entry : props.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        pluginProperties.put(String.valueOf(entry.getKey()), entry.getValue());
                    }
                }
                matched = true;
            }
        } catch (NoSuchMethodException ignored) {
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Failed to read properties() from plugin " + plugin.getClass().getName(), failure);
        }
        if (!matched) {
            throw new IllegalArgumentException(
                    "Unsupported plugin type: " + plugin.getClass().getName()
                            + ". Expected a Class<?> or an object with components()/properties().");
        }
        return this;
    }

    public QinHttpApp property(String key, Object value) {
        Objects.requireNonNull(key, "key");
        if (value != null) {
            pluginProperties.put(key, value);
        }
        return this;
    }

    List<Class<?>> springComponents() {
        return List.copyOf(springComponents);
    }

    Map<String, Object> pluginProperties() {
        return Map.copyOf(pluginProperties);
    }

    synchronized void attachSpringHost(QinSpringMvcHost host) throws Exception {
        springHost = Objects.requireNonNull(host, "host");
        if (started && springApplication == null) {
            springApplication = host.createApplication(this);
        }
    }

    void serviceSpring(HttpServletRequest request, HttpServletResponse response) throws Exception {
        springApplication.service(request, response);
    }

    RouterFunction<ServerResponse> springRoutes() {
        if (routes.isEmpty()) {
            return request -> java.util.Optional.empty();
        }
        var builder = RouterFunctions.route();
        for (Route route : routes) {
            builder.route(RequestPredicates.method(HttpMethod.valueOf(route.method()))
                            .and(RequestPredicates.path(route.path())),
                    request -> {
                        try {
                            return QinSpringMvcHost.toServerResponse(route.handler().handle(
                                    QinSpringMvcHost.toQinRequest(request)));
                        } catch (Exception error) {
                            return QinSpringMvcHost.toServerResponse(QinHttpResponse.json(500,
                                    "{\"error\":\"" + QinJson.escape(Objects.toString(error.getMessage(),
                                            error.getClass().getName())) + "\"}"));
                        }
                    });
        }
        return builder.build();
    }

    String allowedMethods(String path) {
        List<String> allowed = new ArrayList<>();
        for (Route route : routes) {
            if (route.matchPath(path) != null) {
                allowed.add(route.method());
            }
        }
        return joinAllowed(allowed);
    }

    public QinHttpResponse handle(QinHttpRequest request) throws Exception {
        List<String> allowed = new ArrayList<>();
        for (Route route : routes) {
            Map<String, String> params = route.matchPath(request.path());
            if (params == null) {
                continue;
            }
            if (!route.method().equals(request.method())) {
                allowed.add(route.method());
                continue;
            }
            return route.handler().handle(request.withParams(params));
        }
        if (!allowed.isEmpty()) {
            return QinHttpResponse.methodNotAllowed(joinAllowed(allowed));
        }
        return null;
    }

    private static String normalizeMethod(String method) {
        if (method == null || method.isBlank()) {
            throw new IllegalArgumentException("HTTP method must not be blank");
        }
        return method.toUpperCase(Locale.ROOT);
    }

    private static String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Route path must not be blank");
        }
        return path.startsWith("/") ? path : "/" + path;
    }

    private static String joinAllowed(List<String> allowed) {
        StringJoiner joiner = new StringJoiner(", ");
        allowed.stream().distinct().forEach(joiner::add);
        return joiner.toString();
    }

    @FunctionalInterface
    public interface LifecycleHook {
        void run() throws Exception;
    }

    @FunctionalInterface
    public interface QinHttpHandler {
        QinHttpResponse handle(QinHttpRequest request) throws Exception;
    }

    private record Route(String method, String path, QinHttpHandler handler) {
        private Map<String, String> matchPath(String requestPath) {
            String[] routeParts = split(path);
            String[] requestParts = split(requestPath);
            if (routeParts.length != requestParts.length) {
                return null;
            }
            Map<String, String> params = new LinkedHashMap<>();
            for (int i = 0; i < routeParts.length; i++) {
                String routePart = routeParts[i];
                String requestPart = requestParts[i];
                if (routePart.startsWith("{") && routePart.endsWith("}") && routePart.length() > 2) {
                    params.put(routePart.substring(1, routePart.length() - 1), requestPart);
                } else if (!routePart.equals(requestPart)) {
                    return null;
                }
            }
            return params;
        }

        private static String[] split(String path) {
            String normalized = path == null || path.isBlank() ? "/" : path;
            String trimmed = normalized.startsWith("/") ? normalized.substring(1) : normalized;
            if (trimmed.isBlank()) {
                return new String[0];
            }
            return trimmed.split("/");
        }
    }
}
