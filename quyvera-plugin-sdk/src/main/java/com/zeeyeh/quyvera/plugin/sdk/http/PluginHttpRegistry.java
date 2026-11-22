package com.zeeyeh.quyvera.plugin.sdk.http;

/**
 * 插件http注册中心
 * @author Qinloren
 * @date 2026/11/22 14:02
 */
public interface PluginHttpRegistry {

    /**
     * 注册路由
     * @param route 路由注册信息
     */
    void register(PluginHttpRoute route);

    /**
     * 移除指定路由
     * @param method 方法
     * @param path 路径
     */
    void unregister(String method, String path);

    /**
     * 移除当前插件注册的全部 HTTP 路由
     */
    void unregisterAll();
}
