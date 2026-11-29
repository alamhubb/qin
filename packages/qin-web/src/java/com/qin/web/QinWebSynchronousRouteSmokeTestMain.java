package com.qin.web;

import com.qin.lang.runtime.JavaEsmGlobal;
import com.qin.lang.runtime.JavaEsmJson;
import com.qin.runtime.core.QinHttpApp;
import com.qin.runtime.core.QinHttpRequest;
import com.qin.runtime.core.QinHttpResponse;
import com.qin.runtime.core.QinInMemoryJvmRunner;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

/** Exercises the fluent API through Qin compilation and request handling. */
public final class QinWebSynchronousRouteSmokeTestMain {
    public static void main(String[] args) throws Exception {
        var root = Files.createTempDirectory("qin-web-synchronous-routes-");
        var source = root.resolve("main/main.qin");
        Files.createDirectories(source.getParent());
        Files.writeString(root.resolve("qin.config.js"),
                "export default { name: 'synchronous-routes', dependencies: {} };", StandardCharsets.UTF_8);
        Files.writeString(source, """
                import { QinWeb } from "java:com.qin.web";
                import { IllegalStateException } from "java:java.lang";
                import { BigDecimal } from "java:java.math";

                let calls = 0;
                class UserService {
                    calls: number = 0;
                    findAll() {
                        this.calls++;
                        return [{ id: 1, name: "Ada" }, { id: 2, name: "Lin" }];
                    }
                }
                const userService = new UserService();
                class Payload {
                    id: number;
                    name: string;
                    constructor(id: number, name: string) {
                        this.id = id;
                        this.name = name;
                    }
                }
                export const app = QinWeb.create()
                    .get("/users").success(userService.findAll())
                    .get("/service-calls").success(() => ({ calls: userService.calls }))
                    .get("/number").success(123)
                    .get("/decimal").success(1.25)
                    .get("/large").success(1e30)
                    .get("/large-array").success([1e30])
                    .get("/money").success(new BigDecimal("432.123456789012345678"))
                    .get("/nonfinite").success(Infinity)
                    .get("/string").success("hello")
                    .get("/null").success(null)
                    .get("/object").success({ name: "qin", items: [1, true, null] })
                    .get("/class").success(() => new Payload(7, "qin"))
                    .get("/counter").success(() => {
                        calls++;
                        return { count: calls };
                    })
                    .get("/users/{id}").success(request => ({
                        id: request.param("id"), query: request.queryParam("q")
                    }))
                    .post("/echo").status(201).success(request => JSON.parse(request.bodyText()))
                    .delete("/users/{id}").success(request => ({ deleted: request.param("id") }))
                    .get("/raw").success(() => QinWeb.jsonRaw("{\\"ok\\":true}"))
                    .get("/explicit").status(201).success(() => QinWeb.jsonRaw(202, "{\\"ok\\":true}"))
                    .get("/text").text("hello")
                    .get("/text/{id}").status(202).text(request => request.param("id"))
                    .route("GET", "/generic").success(false)
                    .get("/error").status(201).success(() => {
                        throw new IllegalStateException("fixture failure");
                    })
                    .toHttpApp();
                """, StandardCharsets.UTF_8);
        new QinInMemoryJvmRunner().compileAndRunModuleClasses(source, root,
                "com.qin.runtime.generated.SynchronousRoutes", System.getProperty("java.class.path"));
        QinHttpApp app = (QinHttpApp) JavaEsmGlobal.__qin_module_ref_get__("app");
        require(((Number) JavaEsmGlobal.__qin_module_ref_get__("calls")).intValue() == 0,
                "Handler executed while registering routes");
        verify(app, "GET", "/service-calls", "", "", 200, "{\"calls\":1}");
        verify(app, "GET", "/users", "", "", 200,
                "[{\"id\":1,\"name\":\"Ada\"},{\"id\":2,\"name\":\"Lin\"}]");
        verify(app, "GET", "/users", "", "", 200,
                "[{\"id\":1,\"name\":\"Ada\"},{\"id\":2,\"name\":\"Lin\"}]");
        verify(app, "GET", "/service-calls", "", "", 200, "{\"calls\":1}");
        verify(app, "GET", "/number", "", "", 200, "123");
        verify(app, "GET", "/decimal", "", "", 200, "1.25");
        verify(app, "GET", "/large", "", "", 200, "1e30");
        verify(app, "GET", "/large-array", "", "", 200, "[1e30]");
        require(body(request(app, "GET", "/money", "", "")).equals("432.123456789012345678"),
                "Decimal response lost precision");
        verify(app, "GET", "/nonfinite", "", "", 200, "null");
        verify(app, "GET", "/string", "", "", 200, "\"hello\"");
        verify(app, "GET", "/null", "", "", 200, "null");
        verify(app, "GET", "/object", "", "", 200, "{\"name\":\"qin\",\"items\":[1,true,null]}");
        verify(app, "GET", "/class", "", "", 200, "{\"id\":7,\"name\":\"qin\"}");
        verify(app, "GET", "/counter", "", "", 200, "{\"count\":1}");
        verify(app, "GET", "/counter", "", "", 200, "{\"count\":2}");
        verify(app, "GET", "/users/42", "q=qin%20web", "", 200, "{\"id\":\"42\",\"query\":\"qin web\"}");
        verify(app, "POST", "/echo", "", "{\"name\":\"Ada\"}", 201, "{\"name\":\"Ada\"}");
        verify(app, "DELETE", "/users/42", "", "", 200, "{\"deleted\":\"42\"}");
        verify(app, "GET", "/raw", "", "", 200, "{\"ok\":true}");
        verify(app, "GET", "/explicit", "", "", 202, "{\"ok\":true}");
        verify(app, "GET", "/generic", "", "", 200, "false");
        QinHttpResponse text = request(app, "GET", "/text", "", "");
        require(text.status() == 200 && body(text).equals("hello")
                && text.contentType().startsWith("text/plain"), "Fixed text response failed");
        text = request(app, "GET", "/text/42", "", "");
        require(text.status() == 202 && body(text).equals("42"), "Dynamic text response failed");
        QinHttpResponse error = request(app, "GET", "/error", "", "");
        require(error.status() == 500 && body(error).contains("internal server error"), "Error mapping failed");
        require(request(app, "POST", "/number", "", "").status() == 405, "Method mismatch failed");
        require(request(app, "GET", "/missing", "", "") == null, "Missing route handling changed");
        Map<String, Object> circular = new java.util.LinkedHashMap<>();
        circular.put("self", circular);
        QinHttpApp circularApp = QinWeb.create().get("/circular").success(circular).toHttpApp();
        require(request(circularApp, "GET", "/circular", "", "").status() == 500,
                "Circular JSON must enter error handling");
        for (int status : new int[]{99, 600}) {
            try {
                QinWeb.create().get("/").status(status);
                throw new AssertionError("Invalid status was accepted");
            } catch (IllegalArgumentException expected) {
                // Validate status before registering the route.
            }
        }
        System.out.println("QinWebSynchronousRouteSmokeTestMain passed");
    }

    private static void verify(QinHttpApp app, String method, String path, String query,
                               String input, int status, String expected) throws Exception {
        QinHttpResponse response = request(app, method, path, query, input);
        require(response != null && response.status() == status, "Wrong status for " + path);
        require(response.contentType().startsWith("application/json"), "Wrong content type for " + path);
        Object actual = JavaEsmJson.parse(body(response));
        require(java.util.Objects.equals(actual, JavaEsmJson.parse(expected)),
                "Wrong JSON for " + path + " received " + body(response));
    }

    private static QinHttpResponse request(QinHttpApp app, String method, String path,
                                           String query, String body) throws Exception {
        return app.handle(new QinHttpRequest(method, path, query, Map.of(),
                body.getBytes(StandardCharsets.UTF_8), Map.of()));
    }

    private static String body(QinHttpResponse response) {
        return new String(response.body(), StandardCharsets.UTF_8);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
