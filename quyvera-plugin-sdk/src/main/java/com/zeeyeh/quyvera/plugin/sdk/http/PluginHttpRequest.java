package com.zeeyeh.quyvera.plugin.sdk.http;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 插件http请求
 * @author Qinloren
 * @date 2026/11/22 13:14
 */
@Getter
@AllArgsConstructor
public final class PluginHttpRequest {
    private final String method;
    private final String path;
    private final Map<String, String> pathParameters;
    private final Map<String, String> queryParameters;
    private final Map<String, String> headers;
    private final Object body;

    private static Map<String, String> immutableMap(Map<String, String> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyMap();
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(source));
    }

    public String getPathParameter(String name) {
        return pathParameters.get(name);
    }

    public String getQueryParameter(String name) {
        return queryParameters.get(name);
    }

    public String getHeader(String name) {
        if (name == null) {
            return null;
        }
        return headers.entrySet()
                .stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }
}
