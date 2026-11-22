package com.zeeyeh.quyvera.plugin.sdk.extension;

/**
 * 插件扩展注册接口
 * @author Qinloren
 * @date 2026/11/17 09:27
 */
public interface PluginExtensionRegistry {

    /**
     * 注册扩展
     * @param extensionType 扩展接口类型
     * @param name 扩展名称
     * @param extension 扩展实现
     */
    <T> void register(Class<T> extensionType, String name, T extension);
}
