package com.zeeyeh.quyvera.plugin.service.plugin.extensions;

import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionResult;
import com.zeeyeh.quyvera.plugin.sdk.service.PluginApi;
import com.zeeyeh.quyvera.plugin.service.plugin.manager.PluginExtensionManager;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/11/17 10:15
 */
@Component
public class PluginExtensionFacade {

    private final PluginExtensionManager extensionManager;

    public PluginExtensionFacade(
            PluginExtensionManager extensionManager
    ) {
        this.extensionManager = extensionManager;
    }

    /**
     * 执行指定插件扩展。
     * <p>
     * API: extension.execute
     */
    @PluginApi(
            value = "extension.execute",
            params = {"extensionId", "name", "params"}
    )
    public PluginExtensionResult execute(
            String extensionId,
            String name,
            Map<String, Object> params
    ) {
        return extensionManager.execute(
                extensionId,
                name,
                params
        );
    }
}