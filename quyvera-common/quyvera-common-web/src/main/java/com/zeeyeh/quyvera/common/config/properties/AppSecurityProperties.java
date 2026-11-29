package com.zeeyeh.quyvera.common.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 应用安全配置属性
 * @author Qinloren
 * @date 2026/10/20 17:49
 */
@Data
@ConfigurationProperties(prefix = "app.security")
public class AppSecurityProperties {

    /**
     * 是否启用安全配置
     */
    private boolean enabled = false;

    /**
     * 白名单路由
     */
    private List<String> whitelist = new ArrayList<>();
}
