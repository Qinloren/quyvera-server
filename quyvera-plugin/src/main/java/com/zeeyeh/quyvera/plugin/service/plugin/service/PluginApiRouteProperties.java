package com.zeeyeh.quyvera.plugin.service.plugin.service;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Qinloren
 * @date 2026/11/16 22:22
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.plugin.api")
public class PluginApiRouteProperties {

    /**
     * API 命名空间与 Nacos 服务名称的映射。
     * <p>
     * 例如：
     * user -> quyvera-user
     * auth -> quyvera-auth
     */
    private Map<String, String> routes = new HashMap<>();

    /**
     * gRPC 调用超时时间，单位毫秒。
     */
    private long timeoutMillis = 5000;

}