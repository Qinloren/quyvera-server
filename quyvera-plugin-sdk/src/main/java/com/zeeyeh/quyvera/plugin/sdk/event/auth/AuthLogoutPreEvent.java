package com.zeeyeh.quyvera.plugin.sdk.event.auth;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * 退出登录前事件
 * @author Qinloren
 * @date 2026/11/28 20:05
 */
public class AuthLogoutPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 用户Id
     */
    @Getter
    @Setter
    private Long userId;

    /**
     * sessionId
     */
    @Getter
    @Setter
    private String sessionId;

    /**
     * accessId
     */
    @Getter
    @Setter
    private String accessId;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
