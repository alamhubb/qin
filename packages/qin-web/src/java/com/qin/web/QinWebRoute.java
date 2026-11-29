package com.qin.web;

import com.qin.runtime.core.QinHttpResponse;

import java.util.Objects;

/** A synchronous route declaration completed by success or text. */
public final class QinWebRoute {
    private final QinWebApp app;
    private final String method;
    private final String path;
    private final int status;

    QinWebRoute(QinWebApp app, String method, String path, int status) {
        this.app = app;
        this.method = method;
        this.path = path;
        this.status = status;
    }

    public QinWebRoute status(int value) {
        if (value < 100 || value > 599) {
            throw new IllegalArgumentException("HTTP status out of range: " + value);
        }
        return new QinWebRoute(app, method, path, value);
    }

    public QinWebApp success(Object value) {
        return success(request -> value);
    }

    public QinWebApp success(QinWebHandler handler) {
        // A null literal can resolve to this overload and represents JSON null.
        QinWebHandler response = handler == null ? request -> null : handler;
        return app.route(method, path, request -> app.toResponse(response.handle(request), status));
    }

    public QinWebApp text(String value) {
        return text(request -> value);
    }

    public QinWebApp text(QinWebHandler handler) {
        QinWebHandler response = handler == null ? request -> "" : handler;
        return app.route(method, path, request -> QinHttpResponse.text(
                status, Objects.toString(response.handle(request), "")));
    }
}
