package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.alibaba.fastjson2.JSON;
import com.zeeyeh.quyvera.plugin.sdk.dev.PluginTestEventClient;
import com.zeeyeh.quyvera.plugin.sdk.dev.PluginTestExtensionClient;
import com.zeeyeh.quyvera.plugin.sdk.dev.PluginTestRuntimeBridge;
import com.zeeyeh.quyvera.plugin.sdk.dev.PluginTestServiceClient;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionResult;

import java.util.Map;
import java.util.Objects;

/**
 * @author Qinloren
 * @date 2026/11/18 14:50
 */
public final class DevelopmentPluginTestRuntimeBridge
        implements PluginTestRuntimeBridge {

    private final DevelopmentPluginManager pluginManager;

    private final PluginTestEventClient eventClient;

    public DevelopmentPluginTestRuntimeBridge(
            DevelopmentPluginManager pluginManager,
            PluginTestEventClient eventClient
    ) {
        this.pluginManager = Objects.requireNonNull(
                pluginManager,
                "pluginManager"
        );

        this.eventClient = Objects.requireNonNull(
                eventClient,
                "eventClient"
        );
    }

    @Override
    public String pluginName() {
        DevelopmentPluginRuntime runtime =
                pluginManager.getRuntime();

        if (runtime == null || !runtime.isLoaded()) {
            throw new IllegalStateException(
                    "Development plugin is not loaded"
            );
        }

        return runtime.getPlugin().pluginName();
    }

    @Override
    public PluginTestExtensionClient extensionClient() {
        throw new UnsupportedOperationException(
                "SDK extension client belongs to the IPC client JVM"
        );
    }

    @Override
    public PluginTestEventClient eventClient() {
        return eventClient;
    }

    @Override
    public PluginTestServiceClient serviceClient() {
        throw new UnsupportedOperationException(
                "SDK service client belongs to the IPC client JVM"
        );
    }

    /**
     * 在 Runtime 内执行 Extension。
     *
     * 由 IPC 服务端调用。
     */
    public Object executeExtension(
            String extensionId,
            String name,
            Object params
    ) {
        Map<String, Object> requestParams = convertParams(params);

        PluginExtensionResult result =
                pluginManager.getExtensionManager().execute(
                        extensionId,
                        name,
                        requestParams
                );

        if (result == null || result.getResultJson() == null) {
            return null;
        }

        return JSON.parse(result.getResultJson());
    }

    /**
     * 在 Runtime 内执行有返回类型约束的 Extension。
     */
    public <T> T executeExtension(
            String extensionId,
            String name,
            Object params,
            Class<T> resultType
    ) {
        Objects.requireNonNull(resultType, "resultType");

        Object result = executeExtension(
                extensionId,
                name,
                params
        );

        if (result == null) {
            return null;
        }

        return JSON.parseObject(
                JSON.toJSONString(result),
                resultType
        );
    }

    private static Map<String, Object> convertParams(Object params) {
        if (params == null) {
            return null;
        }

        if (params instanceof Map<?, ?> map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> result =
                    (Map<String, Object>) map;

            return result;
        }

        return JSON.parseObject(
                JSON.toJSONString(params),
                Map.class
        );
    }
}