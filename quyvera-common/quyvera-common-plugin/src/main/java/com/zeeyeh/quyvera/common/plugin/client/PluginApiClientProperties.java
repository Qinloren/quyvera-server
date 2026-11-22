package com.zeeyeh.quyvera.common.plugin.client;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/11/17 10:22
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.plugin.api")
public class PluginApiClientProperties {

    /**
     * API 命名空间与 Nacos 服务名称的映射。
     * <p>
     * 例如：
     * extension -> quyvera-plugin-grpc
     * user      -> quyvera-user-grpc
     */
    private Map<String, String> routes = new HashMap<>();

    /**
     * 默认服务名称。
     */
    private String serviceName = "quyvera-plugin-grpc";

    /**
     * gRPC 调用超时时间，单位毫秒。
     */
    private long timeoutMillis = 5000;

    /**
     * 根据 API 名称解析 Nacos 服务名称。
     * <p>
     * extension.execute -> routes.extension
     */
    public String resolveServiceName(String api) {
        if (api == null || api.isBlank()) {
            throw new IllegalArgumentException("API 名称不能为空");
        }

        int index = api.indexOf('.');
        if (index <= 0) {
            return serviceName;
        }

        String namespace = api.substring(0, index);
        String resolved = routes.get(namespace);

        if (resolved == null || resolved.isBlank()) {
            return serviceName;
        }

        return resolved;
    }
}