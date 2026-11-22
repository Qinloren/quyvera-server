package com.zeeyeh.quyvera.plugin.sdk.dev;

/**
 * @author Qinloren
 * @date 2026/11/18 14:44
 */
public interface PluginTestEventSubscription extends AutoCloseable {

    void unsubscribe();

    boolean isActive();

    @Override
    default void close() {
        unsubscribe();
    }
}