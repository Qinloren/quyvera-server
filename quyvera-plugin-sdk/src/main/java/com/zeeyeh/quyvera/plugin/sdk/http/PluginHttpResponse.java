package com.zeeyeh.quyvera.plugin.sdk.http;

import com.sun.source.util.Plugin;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 插件http响应
 * @author Qinloren
 * @date 2026/11/22 13:22
 */
@Getter
public final class PluginHttpResponse {
    private final int status;
    private final Object body;
    private final String contentType;
    private final Map<String, String> headers;

    public PluginHttpResponse(int status, Object body, String contentType, Map<String, String> headers) {
        this.status = status;
        this.body = body;
        this.contentType = contentType;
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(headers));
    }

    public static PluginHttpResponse ok(Object body) {
        return json(200, body);
    }

    public static PluginHttpResponse json(Object body) {
        return json(200, body);
    }

    public static PluginHttpResponse json(int status, Object body) {
        return new PluginHttpResponse(status, body, "application/json;charset=UTF-8", Collections.emptyMap());
    }

    public static PluginHttpResponse text(Object body) {
        return text(200, body);
    }

    public static PluginHttpResponse text(int status, Object body) {
        return new PluginHttpResponse(status, body, "text/plain;charset=UTF-8", Collections.emptyMap());
    }

    public static PluginHttpResponse html(Object body) {
        return html(200, body);
    }

    public static PluginHttpResponse html(int status, Object body) {
        return new PluginHttpResponse(status, body, "text/html;charset=UTF-8", Collections.emptyMap());
    }

    public static PluginHttpResponse empty() {
        return new PluginHttpResponse(204, null, null, Collections.emptyMap());
    }

    public static PluginHttpResponse redirect(int status, String location) {
        return new PluginHttpResponse(status, null, null, Map.of("Location", location));
    }

    public PluginHttpResponse withHeader(String name, String value) {
        Map<String, String> newHeaders = new LinkedHashMap<>(headers);
        newHeaders.put(name, value);
        return new PluginHttpResponse(status, body, contentType, newHeaders);
    }

    public PluginHttpResponse withContentType(String contentType) {
        return new PluginHttpResponse(status, body, contentType, headers);
    }
}
