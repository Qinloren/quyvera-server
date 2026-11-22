package com.zeeyeh.quyvera.plugin.sdk.dev;

/**
 * 插件开发测试异常
 * @author Qinloren
 * @date 2026/11/18 14:28
 */
public class PluginTestException extends RuntimeException {

    public PluginTestException(String message) {
        super(message);
    }

    public PluginTestException(String message, Throwable cause) {
        super(message, cause);
    }
}