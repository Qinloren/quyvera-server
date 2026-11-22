package com.zeeyeh.quyvera.plugin.sdk.event.auth;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 登录后事件
 * @author Qinloren
 * @date 2026/11/17 11:05
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AuthLoginPostEvent extends Event {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 令牌类型
     */
    private String tokenType;

    /**
     * 访问令牌时效
     */
    private Long expiresIn;

    /**
     * 刷新令牌时效
     */
    private Long refreshExpiresIn;

    /**
     * 用户资料详情
     */
    private Map<String, Object> detail = new LinkedHashMap<>();
}
