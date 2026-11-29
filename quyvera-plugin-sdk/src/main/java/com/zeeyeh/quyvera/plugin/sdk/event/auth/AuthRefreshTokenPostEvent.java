package com.zeeyeh.quyvera.plugin.sdk.event.auth;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * 刷新Token前事件
 * @author Qinloren
 * @date 2026/11/29 14:55
 */
public class AuthRefreshTokenPostEvent extends Event {

    /**
     * 刷新Token
     */
    @Getter
    @Setter
    private String token;
}
