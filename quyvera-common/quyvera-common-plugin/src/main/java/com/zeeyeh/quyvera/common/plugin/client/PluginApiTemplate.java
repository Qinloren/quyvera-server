package com.zeeyeh.quyvera.common.plugin.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/11/17 10:41
 */
@Component
public class PluginApiTemplate {

    private final PluginApiClient pluginApiClient;

    private final String callerId;

    public PluginApiTemplate(
            PluginApiClient pluginApiClient,
            @Value("${spring.application.name}") String callerId) {

        this.pluginApiClient = pluginApiClient;
        this.callerId = callerId;

        if (callerId == null || callerId.isBlank()) {
            throw new IllegalArgumentException("spring.application.name cannot be blank");
        }
    }

    /**
     * 调用插件宿主 API。
     */
    public <T> T invoke(
            String api,
            Map<String, Object> params,
            Type returnType) {

        return pluginApiClient.invoke(
                callerId,
                api,
                params,
                returnType
        );
    }

    /**
     * Class 返回类型快捷调用。
     */
    public <T> T invoke(
            String api,
            Map<String, Object> params,
            Class<T> returnType) {

        return pluginApiClient.invoke(
                callerId,
                api,
                params,
                returnType
        );
    }

    /**
     * 无参数调用。
     */
    public <T> T invoke(String api, Class<T> returnType) {
        return invoke(api, Map.of(), returnType);
    }

    /**
     * 无返回值调用。
     */
    public void invoke(String api, Map<String, Object> params) {
        invoke(api, params, Void.class);
    }
}