package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.zeeyeh.quyvera.plugin.sdk.plugin.AbstractPlugin;
import lombok.Getter;
import lombok.Setter;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

public final class DevelopmentPluginRuntime {
    @Getter private final String pluginId;
    @Getter private final Path classesDirectory;
    @Getter private final Path runtimeDirectory;
    @Getter private final DevelopmentPluginClassLoader classLoader;
    @Getter private final AbstractPlugin plugin;
    private final AtomicBoolean loaded = new AtomicBoolean(false);
    @Setter @Getter private DevelopmentPluginExtensionRegistry extensionRegistry;
    @Getter private DevelopmentPluginEventRegistry eventRegistry;

    public DevelopmentPluginRuntime(String pluginId, Path classesDirectory, Path runtimeDirectory,
                                    DevelopmentPluginClassLoader classLoader, AbstractPlugin plugin) {
        this.pluginId = pluginId;
        this.classesDirectory = classesDirectory;
        this.runtimeDirectory = runtimeDirectory;
        this.classLoader = classLoader;
        this.plugin = plugin;
    }

    public boolean isLoaded() { return loaded.get(); }
    public void markLoaded() { loaded.set(true); }
    public void markUnloaded() { loaded.set(false); }
    public void setEventRegistry(DevelopmentPluginEventRegistry eventRegistry) { this.eventRegistry = eventRegistry; }
}
