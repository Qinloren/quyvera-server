package com.zeeyeh.quyvera.plugin.service.plugin.extensions;

import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionRegistry;
import com.zeeyeh.quyvera.plugin.service.plugin.manager.PluginExtensionManager;

import java.util.Objects;

/**
 * @author Qinloren
 * @date 2026/11/17 09:31
 */
public class PluginExtensionRegistryBinding
        implements PluginExtensionRegistry {

    private final String pluginId;

    private final PluginExtensionManager extensionManager;

    public PluginExtensionRegistryBinding(
            String pluginId,
            PluginExtensionManager extensionManager
    ) {
        this.pluginId = Objects.requireNonNull(pluginId);
        this.extensionManager = Objects.requireNonNull(extensionManager);
    }

    @Override
    public <T> void register(
            Class<T> extensionType,
            String name,
            T extension
    ) {
        extensionManager.register(
                pluginId,
                extensionType,
                name,
                extension
        );
    }
}