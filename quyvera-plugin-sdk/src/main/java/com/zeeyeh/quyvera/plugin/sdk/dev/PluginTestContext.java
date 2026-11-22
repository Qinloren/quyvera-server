package com.zeeyeh.quyvera.plugin.sdk.dev;

public interface PluginTestContext extends AutoCloseable {

    PluginTestExtensionClient extensions();

    PluginTestEventClient events();

    PluginTestServiceClient services();

    String pluginName();

    static PluginTestContext connect() {
        return PluginTestContextFactory.connect();
    }

    @Override
    void close();
}