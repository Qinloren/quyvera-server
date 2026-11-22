package com.zeeyeh.quyvera.plugin.sdk.dev;

/**
 * @author Qinloren
 * @date 2026/11/18 14:45
 */
public final class DefaultPluginTestContextProvider
        implements PluginTestContextProvider {

    private final PluginTestRuntimeBridge bridge;

    public DefaultPluginTestContextProvider(
            PluginTestRuntimeBridge bridge
    ) {
        this.bridge = bridge;
    }

    @Override
    public PluginTestContext createContext() {
        return new DefaultPluginTestContext(bridge);
    }
}