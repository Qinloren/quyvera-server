package com.zeeyeh.quyvera.plugin.service.plugin.manager;

import com.zeeyeh.quyvera.plugin.sdk.http.PluginHttpRoute;
import com.zeeyeh.quyvera.plugin.service.plugin.http.PluginHttpRouteRegistration;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 插件http路由管理器
 * @author Qinloren
 * @date 2026/11/22 14:14
 */
@Component
public class PluginHttpRouteManager {

    /**
     * 路由解析器
     */
    @Getter
    private final PathPatternParser pathPatternParser = new PathPatternParser();

    /**
     * 全局路由
     */
    private final Map<RouteKey, PluginHttpRouteRegistration> routes = new ConcurrentHashMap<>();

    private final Map<String, Map<RouteKey, PluginHttpRouteRegistration>> pluginRoutes = new ConcurrentHashMap<>();

    public synchronized PluginHttpRouteRegistration register(String pluginId, PluginHttpRoute route) {
        validatePluginId(pluginId);
        if (route == null) {
            throw new IllegalArgumentException("route cannot be null");
        }
        PluginHttpRouteRegistration routeRegistration = new PluginHttpRouteRegistration(pluginId, route, pathPatternParser);
        RouteKey routeKey = new RouteKey(routeRegistration.getMethod(), routeRegistration.getFullPath());
        PluginHttpRouteRegistration existing = routes.get(routeKey);
        if (existing != null) {
            throw new IllegalStateException("HTTP route already registered: " +
                    routeRegistration.getMethod() +
                    " " +
                    routeRegistration.getFullPath() +
                    ", owner plugin: " +
                    existing.getPluginId());
        }
        routes.put(routeKey, routeRegistration);
        pluginRoutes.computeIfAbsent(pluginId, ignored -> new ConcurrentHashMap<>()).put(routeKey, routeRegistration);
        return routeRegistration;
    }

    public synchronized void unregister(String pluginId, String method, String path) {
        validatePluginId(pluginId);
        String fullPath = PluginHttpRouteRegistration.buildFullPath(pluginId, normalizePath(path));
        RouteKey key = new RouteKey(method.toUpperCase(Locale.ROOT), fullPath);
        PluginHttpRouteRegistration routeRegistration = routes.get(key);
        if (routeRegistration == null) {
            return;
        }
        if (!routeRegistration.getPluginId().equals(pluginId)) {
            throw new IllegalStateException("Cannot unregister route owned by another plugin");
        }
        routes.remove(key, routeRegistration);
        Map<RouteKey, PluginHttpRouteRegistration> ownedRoutes = pluginRoutes.get(pluginId);
        if (ownedRoutes != null) {
            ownedRoutes.remove(key);
            if (ownedRoutes.isEmpty()) {
                pluginRoutes.remove(pluginId);
            }
        }
    }

    public synchronized void unregisterAll(String pluginId) {
        validatePluginId(pluginId);
        Map<RouteKey, PluginHttpRouteRegistration> ownedRoutes = pluginRoutes.remove(pluginId);
        if (ownedRoutes == null) {
            return;
        }
        ownedRoutes.forEach(routes::remove);
    }

    public PluginHttpRouteRegistration getRoute(String method, String fullPath) {
        return routes.get(new RouteKey(method.toUpperCase(Locale.ROOT), fullPath));
    }

    public Map<RouteKey, PluginHttpRouteRegistration> getRoutes() {
        return Map.copyOf(routes);
    }

    public Map<RouteKey, PluginHttpRouteRegistration> getPluginRoutes(String pluginId) {
        Map<RouteKey, PluginHttpRouteRegistration> ownedRoutes = pluginRoutes.get(pluginId);
        if (ownedRoutes == null) {
            return Map.of();
        }
        return Map.copyOf(ownedRoutes);
    }

    private void validatePluginId(String pluginId) {
        if (StringUtils.isBlank(pluginId)) {
            throw new IllegalArgumentException("Plugin Id cannot be empty.");
        }
    }

    private static String normalizePath(String path) {
        if (StringUtils.isBlank(path)) {
            throw new IllegalArgumentException("Plugin Path cannot be empty.");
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

    /**
     * 路由Key
     * @param method
     * @param path
     */
    public record RouteKey(String method, String path) {
    }
}
