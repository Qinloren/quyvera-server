package com.zeeyeh.quyvera.plugin.sdk.http;

import lombok.Getter;

/**
 * 插件请求路由选项
 * @author Qinloren
 * @date 2026/11/22 13:35
 */
@Getter
public final class PluginHttpRouteOptions {
    private final boolean authenticationRequired;

    private PluginHttpRouteOptions(boolean authenticationRequired) {
        this.authenticationRequired = authenticationRequired;
    }

    /**
     * 默认需要认证
     */
    public static PluginHttpRouteOptions defaults() {
        return authenticated();
    }

    /**
     * 需要认证
     */
    public static PluginHttpRouteOptions authenticated() {
        return new PluginHttpRouteOptions(true);
    }

    public static PluginHttpRouteOptions publicRoute() {
        return new PluginHttpRouteOptions(false);
    }

}
