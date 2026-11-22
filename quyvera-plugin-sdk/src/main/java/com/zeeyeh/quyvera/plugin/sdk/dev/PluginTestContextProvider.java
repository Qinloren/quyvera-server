package com.zeeyeh.quyvera.plugin.sdk.dev;

/**
 * 测试上下文提供者。
 * @author Qinloren
 * @date 2026/11/18 14:40
 */
public interface PluginTestContextProvider {

    /**
     * 创建测试上下文。
     */
    PluginTestContext createContext();
}