package com.zeeyeh.quyvera.plugin.sdk.dev;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Qinloren
 * @date 2026/11/18 14:42
 */
@Getter
@AllArgsConstructor
public final class PluginTestExtensionInfo {

    private final String extensionId;

    private final String name;

    private final String pluginName;

    private final Class<?> implementationType;
}