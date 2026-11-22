package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionRegistry;
import lombok.Getter;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Qinloren
 * @date 2026/11/18 12:01
 */
public final class DevelopmentPluginExtensionRegistry
        implements PluginExtensionRegistry {

    /**
     * -- GETTER --
     *  获取当前插件 ID。
     *
     */
    @Getter
    private final String pluginId;

    private final DevelopmentPluginExtensionManager
            extensionManager;

    public DevelopmentPluginExtensionRegistry(
            String pluginId,
            DevelopmentPluginExtensionManager extensionManager
    ) {

        if (pluginId == null || pluginId.isBlank()) {
            throw new IllegalArgumentException(
                    "pluginId 不能为空"
            );
        }

        this.pluginId = pluginId;

        this.extensionManager =
                Objects.requireNonNull(
                        extensionManager,
                        "extensionManager"
                );
    }

    /**
     * 注册 Extension。
     *
     * @param extensionType Extension 类型
     * @param name          Extension 名称
     * @param extension     Extension 实例
     * @param <T>           Extension 类型
     */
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