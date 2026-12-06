package com.qin.web;

import com.qin.runtime.core.QinHttpResponse;
import com.qin.runtime.core.QinHttpApp;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class QinWeb {
    private static final MediaType JSON_UTF8 = new MediaType("application", "json", StandardCharsets.UTF_8);

    private QinWeb() {
    }

    public static QinWebApp create() {
        return new QinWebApp();
    }

    /** Starts a Qin application through the launcher and the native Spring Boot context. */
    public static QinHttpApp run() {
        return controllerClients(QinHttpApp.springBoot());
    }

    /** Enables same-origin browser clients for this application's Spring REST controllers. */
    public static QinHttpApp controllerClients(QinHttpApp app) {
        return app.component(QinWebControllerClients.class);
    }

    public static QinWebResult jsonRaw(String json) {
        return jsonRaw(200, json);
    }

    public static QinWebResult jsonRaw(int status, String json) {
        return QinWebResult.jsonRaw(status, json);
    }

    /** Sends a JSON document already encoded by the caller from a Spring MVC controller. */
    public static ResponseEntity<String> jsonResponse(String json) {
        return ResponseEntity.ok().contentType(JSON_UTF8).body(Objects.requireNonNullElse(json, "null"));
    }

    public static QinHttpResponse text(String text) {
        return QinHttpResponse.text(text);
    }

    public static QinHttpResponse text(int status, String text) {
        return QinHttpResponse.text(status, text);
    }

    public static QinHttpResponse html(String html) {
        return QinHttpResponse.text(200, html, "text/html; charset=utf-8");
    }

    public static QinHttpResponse html(int status, String html) {
        return QinHttpResponse.text(status, html, "text/html; charset=utf-8");
    }
}
