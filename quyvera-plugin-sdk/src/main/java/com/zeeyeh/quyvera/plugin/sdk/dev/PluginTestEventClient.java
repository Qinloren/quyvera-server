package com.zeeyeh.quyvera.plugin.sdk.dev;

public interface PluginTestEventClient {
    void publish(Object event);
    <T> PluginTestEventSubscription listen(Class<T> eventType, PluginTestEventListener<T> listener);
    void clear();
}
