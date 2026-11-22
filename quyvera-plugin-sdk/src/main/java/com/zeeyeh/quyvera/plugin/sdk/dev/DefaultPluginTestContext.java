package com.zeeyeh.quyvera.plugin.sdk.dev;

/**
 * @author Qinloren
 * @date 2026/11/18 14:45
 */
public final class DefaultPluginTestContext implements PluginTestContext {

    private final PluginTestRuntimeBridge bridge;

    public DefaultPluginTestContext(PluginTestRuntimeBridge bridge) {
        if (bridge == null) {
            throw new IllegalArgumentException("bridge cannot be null");
        }

        this.bridge = bridge;
    }

    @Override
    public PluginTestExtensionClient extensions() {
        return bridge.extensionClient();
    }

    @Override
    public PluginTestEventClient events() {
        return bridge.eventClient();
    }

    @Override
    public PluginTestServiceClient services() {
        return bridge.serviceClient();
    }

    @Override
    public String pluginName() {
        return bridge.pluginName();
    }

    @Override
    public void close() {
        try {
            services().close();
        } finally {
            events().clear();
        }
    }
}