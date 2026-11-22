package com.zeeyeh.quyvera.plugin.service.plugin.http;

import com.zeeyeh.quyvera.plugin.sdk.http.PluginHttpRegistry;
import com.zeeyeh.quyvera.plugin.sdk.http.PluginHttpRoute;
import com.zeeyeh.quyvera.plugin.service.plugin.manager.PluginHttpRouteManager;
import lombok.Getter;

/**
 * @author Qinloren
 * @date 2026/11/22 16:15
 */
public class PluginHttpRegistryImpl implements PluginHttpRegistry {

    public static final String PUBLIC_HTTP_PUBLIC_ROUTE_ATTRIBUTE = "QUYVER_PUBLIC_HTTP_PUBLIC_ROUTE";

    @Getter
    private final String pluginId;
    private final PluginHttpRouteManager routeManager;

    public PluginHttpRegistryImpl(String pluginId, PluginHttpRouteManager routeManager) {
        this.routeManager = routeManager;
        this.pluginId = pluginId;
    }

    @Override
    public void register(PluginHttpRoute route) {
        routeManager.register(pluginId, route);
    }

    @Override
    public void unregister(String method, String path) {
        routeManager.unregister(pluginId, method, path);
    }

    @Override
    public void unregisterAll() {
        routeManager.unregisterAll(pluginId);
    }
}
