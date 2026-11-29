package com.zeeyeh.quyvera.plugin.sdk.event.auth;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 退出登录后事件
 * @author Qinloren
 * @date 2026/11/28 20:16
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AuthLogoutPostEvent extends Event {
    private boolean vetoed;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * sessionId
     */
    private String sessionId;

    /**
     * accessId
     */
    private String accessId;
}
