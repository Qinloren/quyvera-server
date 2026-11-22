package com.zeeyeh.quyvera.plugin.sdk.http;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Objects;

/**
 * 插件http路由
 * @author Qinloren
 * @date 2026/11/22 13:40
 */
@Getter
public class PluginHttpRoute {
    private final String method;
    private final String path;
    private final PluginHttpHandler handler;
    private final PluginHttpRouteOptions options;

    public PluginHttpRoute(String method, String path, PluginHttpHandler handler, PluginHttpRouteOptions options) {
        this.method = method;
        this.path = path;
        this.handler = Objects.requireNonNull(handler, "handler must not be null");
        this.options = options == null ? PluginHttpRouteOptions.defaults() : options;
    }

    private static String normalizeMethod(String method) {
        if (StringUtils.isBlank(method)) {
            throw new IllegalArgumentException("HTTP method must not be blank");
        }
        return method.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizePath(String path) {
        if (StrUtil.isBlank(path)) {
            throw new IllegalArgumentException("HTTP path must not be blank");
        }
        String normalized = path.trim();
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
