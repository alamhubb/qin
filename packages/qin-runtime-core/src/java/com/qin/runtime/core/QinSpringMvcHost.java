package com.qin.runtime.core;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.websocket.Endpoint;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerContainer;
import jakarta.websocket.server.ServerEndpointConfig;
import jakarta.websocket.server.ServerEndpointConfig.Configurator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.servlet.function.support.RouterFunctionMapping;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Owns the only HTTP listener. Compiler/watchers and MVC generations share this JVM. */
final class QinSpringMvcHost implements AutoCloseable {
    private final QinDevServer.RuntimeView runtime;
    private final boolean devMode;
    private final Set<Session> hmrClients = ConcurrentHashMap.newKeySet();
    private ConfigurableApplicationContext context;
    private jakarta.servlet.ServletContext servletContext;
    private QinSpringMvcApplication emptyApplication;
    private Thread broadcaster;

    QinSpringMvcHost(QinDevServer.RuntimeView runtime, boolean devMode) {
        this.runtime = runtime;
        this.devMode = devMode;
    }

    void start(int port) throws Exception {
        SpringApplication application = new SpringApplication(HostConfiguration.class);
        application.setWebApplicationType(WebApplicationType.SERVLET);
        application.setRegisterShutdownHook(false);
        application.setDefaultProperties(Map.of("server.port", port, "spring.main.banner-mode", "off"));
        application.addInitializers(root -> {
            context = root;
            var registration = new ServletRegistrationBean<>(new HttpServlet() {
                @Override
                public void init() throws ServletException {
                    servletContext = getServletContext();
                    try {
                        emptyApplication = createApplication(QinHttpApp.create());
                        runtime.attachSpringHost(QinSpringMvcHost.this);
                        if (devMode) {
                            startHmr();
                        }
                    } catch (Exception error) {
                        throw new ServletException("Cannot initialize Qin MVC application", error);
                    }
                }

                @Override
                protected void service(HttpServletRequest request, HttpServletResponse response)
                        throws ServletException, IOException {
                    try {
                        runtime.serviceHttpRequest(request, response, QinSpringMvcHost.this);
                    } catch (Exception error) {
                        throw new ServletException(error);
                    }
                }
            }, "/");
            registration.setName("qinWeb");
            registration.setLoadOnStartup(1);
            root.getBeanFactory().registerSingleton("qinWebServlet", registration);
        });
        try {
            context = application.run();
        } catch (Exception | Error failure) {
            close();
            throw failure;
        }
    }

    synchronized void startBoot(int port, QinSpringBootProject project, Method entry, QinHttpApp app,
                                List<String> args) throws Exception {
        ClassLoader loader = entry.getDeclaringClass().getClassLoader();
        Class<?> primarySource = Class.forName(project.configurationClass(), false, loader);
        SpringApplication application = new SpringApplication(new DefaultResourceLoader(loader), primarySource);
        application.setMainApplicationClass(primarySource);
        application.setRegisterShutdownHook(false);
        application.setDefaultProperties(Map.of("server.port", port));
        application.addInitializers(root -> {
            Map<String, Object> pluginProps = app.pluginProperties();
            if (!pluginProps.isEmpty()) {
                root.getEnvironment().getPropertySources().addFirst(
                        new org.springframework.core.env.MapPropertySource("qinPluginProperties", pluginProps));
            }
            com.qin.runtime.spring.QinSpringHostSupport.registerSpringBeans(root, app.springComponents());
            ((GenericApplicationContext) root).registerBean("qinFrontendMapping", RouterFunctionMapping.class, () -> {
                var mapping = new RouterFunctionMapping(RouterFunctions.route(
                        request -> !request.path().startsWith("/api/") && !request.path().equals("/api")
                                && !request.path().equals("/error"),
                        request -> serveFrontend(app, request)));
                mapping.setOrder(Integer.MAX_VALUE - 2);
                return mapping;
            });
        });
        Thread thread = Thread.currentThread();
        ClassLoader previousLoader = thread.getContextClassLoader();
        try {
            thread.setContextClassLoader(loader);
            context = application.run(args.toArray(String[]::new));
            servletContext = ((WebApplicationContext) context).getServletContext();
            if (devMode) {
                startHmr();
            }
        } catch (Exception | Error failure) {
            try {
                close();
            } catch (RuntimeException | Error cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        } finally {
            thread.setContextClassLoader(previousLoader);
        }
    }

    QinSpringMvcApplication createApplication(QinHttpApp app) throws Exception {
        return new QinSpringMvcApplication(app, this, context, servletContext);
    }

    int port() {
        return com.qin.runtime.spring.QinSpringHostSupport.resolvePort(context);
    }

    void service(QinHttpApp app, HttpServletRequest request, HttpServletResponse response) throws Exception {
        if (app == null) {
            emptyApplication.service(request, response);
        } else {
            app.attachSpringHost(this);
            app.serviceSpring(request, response);
        }
    }

    RouterFunction<ServerResponse> frontendRoutes(QinHttpApp app) {
        return RouterFunctions.route(request -> true, request -> serveFrontend(app, request));
    }

    private ServerResponse serveFrontend(QinHttpApp app, ServerRequest request) throws Exception {
        String allowed = app.allowedMethods(request.path());
        QinViteFrontend vite = runtime.viteFrontend();
        if (allowed.isEmpty() && vite != null && !request.path().startsWith("/api/")) {
            return vite.handle(request);
        }
        QinHttpResponse response = allowed.isEmpty()
                ? QinDevServer.frontendResponse(runtime, devMode, request)
                : QinHttpResponse.methodNotAllowed(allowed);
        return toServerResponse(response);
    }

    static QinHttpRequest toQinRequest(ServerRequest request) throws IOException {
        HttpServletRequest servlet = request.servletRequest();
        Map<String, String> headers = new LinkedHashMap<>();
        var names = servlet.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            headers.put(name, servlet.getHeader(name));
        }
        return new QinHttpRequest(request.method().name(), request.path(), servlet.getQueryString(), headers,
                servlet.getInputStream().readAllBytes(), request.pathVariables());
    }

    static ServerResponse toServerResponse(QinHttpResponse response) {
        var builder = ServerResponse.status(response.status());
        builder.header("Content-Type", response.contentType());
        response.headers().forEach((name, value) -> builder.header(name, value));
        return builder.body(response.body());
    }

    private void startHmr() throws Exception {
        ServerContainer container = (ServerContainer) servletContext.getAttribute(ServerContainer.class.getName());
        if (container == null) {
            throw new IllegalStateException("Tomcat WebSocket support is required for Qin HMR");
        }
        QinViteFrontend vite = runtime.viteFrontend();
        if (vite != null) {
            container.addEndpoint(ServerEndpointConfig.Builder.create(Endpoint.class, vite.hmrPath())
                    .subprotocols(java.util.List.of("vite-hmr", "vite-ping"))
                    .configurator(new Configurator() {
                        @Override
                        public <T> T getEndpointInstance(Class<T> type) {
                            return type.cast(new Endpoint() {
                                @Override
                                public void onOpen(Session session, EndpointConfig config) {
                                    try { vite.openWebSocket(session); }
                                    catch (Exception failure) {
                                        try { session.close(); }
                                        catch (IOException ignored) { /* The browser may already be disconnected. */ }
                                    }
                                }

                                @Override
                                public void onClose(Session session, jakarta.websocket.CloseReason reason) {
                                    vite.closeWebSocket(session);
                                }

                                @Override
                                public void onError(Session session, Throwable error) {
                                    vite.closeWebSocket(session);
                                }
                            });
                        }
                    }).build());
            return;
        }
        container.addEndpoint(ServerEndpointConfig.Builder.create(Endpoint.class, "/@qin/hmr")
                .configurator(new ServerEndpointConfig.Configurator() {
                    @Override
                    public <T> T getEndpointInstance(Class<T> type) {
                        Endpoint endpoint = new Endpoint() {
                            @Override
                            public void onOpen(Session session, EndpointConfig config) {
                                hmrClients.add(session);
                                send(session, "{\"type\":\"connected\",\"version\":" + runtime.version() + "}");
                            }

                            @Override
                            public void onClose(Session session, jakarta.websocket.CloseReason reason) {
                                hmrClients.remove(session);
                            }

                            @Override
                            public void onError(Session session, Throwable error) {
                                hmrClients.remove(session);
                            }
                        };
                        return type.cast(endpoint);
                    }
                }).build());
        broadcaster = Thread.ofPlatform().daemon().name("qin-hmr-version-broadcaster").start(() -> {
            long observed = runtime.version();
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    long next = runtime.version();
                    if (next != observed) {
                        observed = next;
                        for (String message : runtime.consumeHmrMessages()) {
                            broadcast(message);
                        }
                        broadcast("{\"type\":\"update\",\"version\":" + next + "}");
                    }
                    Thread.sleep(250);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        });
    }

    private void broadcast(String message) {
        hmrClients.forEach(session -> send(session, message));
    }

    private void send(Session session, String message) {
        try {
            session.getAsyncRemote().sendText(message, result -> {
                if (!result.isOK()) {
                    hmrClients.remove(session);
                    try {
                        session.close();
                    } catch (IOException ignored) {
                        // Tomcat may already have closed the failed connection.
                    }
                }
            });
        } catch (IllegalStateException closedSession) {
            // A client can disconnect between the broadcaster snapshot and send.
            hmrClients.remove(session);
        }
    }

    @Override
    public synchronized void close() {
        if (broadcaster != null) {
            broadcaster.interrupt();
            broadcaster = null;
        }
        hmrClients.forEach(session -> {
            try {
                session.close();
            } catch (IOException ignored) {
                // Continue closing the remaining sessions and the server.
            }
        });
        hmrClients.clear();
        if (emptyApplication != null) {
            emptyApplication.close();
            emptyApplication = null;
        }
        if (context != null) {
            try {
                context.close();
            } finally {
                context = null;
                servletContext = null;
            }
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(excludeName = {
            "org.springframework.boot.webmvc.autoconfigure.DispatcherServletAutoConfiguration",
            "org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration",
            "org.springframework.boot.webmvc.autoconfigure.error.ErrorMvcAutoConfiguration"
    })
    static class HostConfiguration {
    }
}
