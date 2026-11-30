package com.qin.web;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ValueConstants;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/** Browser clients for REST methods registered by the active Spring MVC application. */
@RestController
public final class QinWebControllerClients {
    private static final Pattern PATH = Pattern.compile("(?:/[^/?#*{}\\\\]+|/\\{[\\w.-]+})+|/");
    private static final Pattern PATH_VARIABLE = Pattern.compile("\\{([\\w.-]+)}");
    private final RequestMappingHandlerMapping mappings;

    public QinWebControllerClients(@Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mappings) {
        this.mappings = mappings;
    }

    @GetMapping(value = "/api/_qin/controller-clients", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Route>> routes() {
        Map<String, Route> routes = new LinkedHashMap<>();
        Set<String> seen = new HashSet<>();
        Map<String, Class<?>> controllers = new LinkedHashMap<>();
        Set<String> ambiguousControllers = new HashSet<>();
        mappings.getHandlerMethods().forEach((mapping, handler) -> {
            Class<?> type = handler.getBeanType();
            if (type == QinWebControllerClients.class || !AnnotatedElementUtils.hasAnnotation(type, RestController.class)) {
                return;
            }
            String controller = type.getSimpleName();
            Class<?> previous = controllers.putIfAbsent(controller, type);
            if (previous != null && previous != type) ambiguousControllers.add(controller);
            String name = controller + "." + handler.getMethod().getName();
            if (!seen.add(name)) {
                routes.remove(name);
                return;
            }
            Route route = describe(mapping, handler);
            if (route != null) routes.put(name, route);
        });
        routes.keySet().removeIf(name -> ambiguousControllers.contains(name.substring(0, name.indexOf('.'))));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(routes);
    }

    @GetMapping(value = "/@qin/web-client.js", produces = "text/javascript;charset=UTF-8")
    public ResponseEntity<String> browserModule() {
        return ResponseEntity.ok().cacheControl(CacheControl.noCache()).body(BROWSER_MODULE);
    }

    private static Route describe(RequestMappingInfo mapping, HandlerMethod handler) {
        Set<String> paths = mapping.getPatternValues();
        var methods = mapping.getMethodsCondition().getMethods();
        if (paths.size() != 1 || methods.size() != 1 || !mapping.getHeadersCondition().isEmpty()
                || !mapping.getParamsCondition().isEmpty() || mapping.getCustomCondition() != null) return null;
        String path = paths.iterator().next();
        if (!PATH.matcher(path).matches() || path.startsWith("//")) return null;
        String method = methods.iterator().next().name();
        if (!Set.of("GET", "POST", "PUT", "PATCH", "DELETE").contains(method)) return null;
        Set<MediaType> consumes = mapping.getConsumesCondition().getConsumableMediaTypes();
        if (!mapping.getConsumesCondition().isEmpty() && consumes.stream()
                .noneMatch(type -> type.includes(MediaType.APPLICATION_JSON))) return null;

        List<Parameter> parameters = new ArrayList<>();
        for (MethodParameter parameter : handler.getMethodParameters()) {
            Parameter binding = binding(parameter);
            if (binding == null) return null;
            parameters.add(binding);
        }
        Set<String> suppliedPathVariables = new HashSet<>();
        int bodyCount = 0;
        for (Parameter parameter : parameters) {
            if (parameter.kind().equals("path")) suppliedPathVariables.add(parameter.name());
            if (parameter.kind().equals("body")) bodyCount++;
        }
        Set<String> pathVariables = new HashSet<>();
        PATH_VARIABLE.matcher(path).results().forEach(match -> pathVariables.add(match.group(1)));
        if (!pathVariables.equals(suppliedPathVariables) || bodyCount > 1 || (bodyCount > 0 && method.equals("GET"))) {
            return null;
        }
        return new Route(method, path, List.copyOf(parameters));
    }

    private static Parameter binding(MethodParameter parameter) {
        RequestParam query = parameter.getParameterAnnotation(RequestParam.class);
        if (query != null) {
            String name = parameterName(query.name(), query.value(), parameter);
            return name == null ? null : new Parameter("query", name, query.required()
                    && query.defaultValue().equals(ValueConstants.DEFAULT_NONE) && !parameter.isOptional());
        }
        PathVariable path = parameter.getParameterAnnotation(PathVariable.class);
        if (path != null) {
            String name = parameterName(path.name(), path.value(), parameter);
            return name == null ? null : new Parameter("path", name, true);
        }
        RequestBody body = parameter.getParameterAnnotation(RequestBody.class);
        if (body != null) return new Parameter("body", "", body.required() && !parameter.isOptional());
        if (parameter.getParameterType() == InputStream.class) return new Parameter("body", "", true);
        return null;
    }

    private static String parameterName(String name, String alias, MethodParameter parameter) {
        if (!name.isEmpty()) return name;
        if (!alias.isEmpty()) return alias;
        var reflected = Objects.requireNonNull(parameter.getMethod()).getParameters()[parameter.getParameterIndex()];
        return reflected.isNamePresent() ? reflected.getName() : null;
    }

    public record Route(String method, String path, List<Parameter> parameters) {}

    public record Parameter(String kind, String name, boolean required) {}

    private static final String BROWSER_MODULE = """
            let routesPromise;

            async function readResponse(response) {
                const text = await response.text();
                const mediaType = (response.headers.get('content-type') || '').split(';')[0];
                const json = mediaType === 'application/json' || mediaType.endsWith('+json');
                const payload = text ? (json ? JSON.parse(text) : text) : undefined;
                if (!response.ok) {
                    const error = new Error(payload?.detail || payload?.message || payload?.error
                        || response.statusText || `HTTP ${response.status}`);
                    error.status = response.status;
                    throw error;
                }
                return payload;
            }

            function routes() {
                return routesPromise ??= fetch('/api/_qin/controller-clients', {
                    headers: { Accept: 'application/json' }, credentials: 'same-origin'
                }).then(readResponse).catch(error => {
                    routesPromise = undefined;
                    throw error;
                });
            }

            export async function callController(controller, method, args) {
                const name = `${controller}.${method}`;
                const registry = await routes();
                const route = Object.hasOwn(registry, name) ? registry[name] : undefined;
                if (!route) throw new Error(`No browser-callable Spring route for ${name}`);
                if (args.length > route.parameters.length) throw new TypeError(`Too many arguments for ${name}`);
                let path = route.path;
                const query = new URLSearchParams();
                const headers = { Accept: 'application/json, text/plain, */*' };
                const request = { method: route.method, headers, credentials: 'same-origin' };
                route.parameters.forEach((parameter, index) => {
                    const value = args[index];
                    if (value == null) {
                        if (parameter.required) throw new TypeError(`Missing argument ${index + 1} for ${name}`);
                        return;
                    }
                    if (parameter.kind === 'path') {
                        const segment = String(value);
                        if (!segment || segment === '.' || segment === '..') throw new TypeError(`Invalid path parameter for ${name}`);
                        path = path.replaceAll(`{${parameter.name}}`, encodeURIComponent(segment));
                    } else if (parameter.kind === 'query') {
                        for (const item of Array.isArray(value) ? value : [value]) query.append(parameter.name, item);
                    } else {
                        headers['Content-Type'] = 'application/json';
                        request.body = JSON.stringify(value);
                    }
                });
                const url = new URL(path, location.origin);
                if (url.origin !== location.origin) throw new TypeError(`Invalid Spring route for ${name}`);
                url.search = query.toString();
                return readResponse(await fetch(url, request));
            }
            """;
}
