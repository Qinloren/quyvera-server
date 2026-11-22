package com.zeeyeh.quyvera.plugin.sdk.dev;

/**
 * @author Qinloren
 * @date 2026/11/18 14:43
 */
@FunctionalInterface
public interface PluginTestEventListener<T> {

    void onEvent(T event);
}