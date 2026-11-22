package com.zeeyeh.quyvera.plugin.service.plugin.service;

import com.zeeyeh.quyvera.plugin.sdk.service.PluginServiceInvoker;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/11/16 21:01
 */
@Component
public class PluginServiceInvokerFactory {

    private final PluginServiceDispatcher dispatcher;

    public PluginServiceInvokerFactory(
            PluginServiceDispatcher dispatcher
    ) {
        this.dispatcher = dispatcher;
    }

    public PluginServiceInvoker create(String pluginId) {
        return new PluginServiceInvoker() {
            @Override
            public <T> T invoke(String api, Map<String, Object> params, Type returnType) {
                return dispatcher.invoke(pluginId, api, params, returnType);
            }
        };
    }
}