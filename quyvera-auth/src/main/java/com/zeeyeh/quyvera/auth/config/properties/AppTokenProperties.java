package com.zeeyeh.quyvera.auth.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 应用token配置属性
 * @author Qinloren
 * @date 2026/11/27 17:54
 */
@Data
@ConfigurationProperties(prefix = "app.token")
public class AppTokenProperties {
    /**
     * token 密钥
     */
    private String secret;

    /**
     * Access Token 过期时间
     */
    private int accessExpire;

    /**
     * Refresh Token 过期时间
     */
    private int refreshExpire;
}
