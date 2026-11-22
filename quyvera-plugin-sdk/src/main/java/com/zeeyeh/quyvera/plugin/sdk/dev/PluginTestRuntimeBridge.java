package com.zeeyeh.quyvera.plugin.sdk.dev;

/**
 * @author Qinloren
 * @date 2026/11/18 14:44
 */
public interface PluginTestRuntimeBridge {

    String pluginName();

    PluginTestExtensionClient extensionClient();

    PluginTestEventClient eventClient();

    PluginTestServiceClient serviceClient();
}