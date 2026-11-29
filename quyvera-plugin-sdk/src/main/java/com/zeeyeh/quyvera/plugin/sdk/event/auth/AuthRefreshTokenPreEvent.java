package com.zeeyeh.quyvera.plugin.sdk.event.auth;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * 刷新Token前事件
 * @author Qinloren
 * @date 2026/11/29 14:52
 */
public class AuthRefreshTokenPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 刷新Token
     */
    @Getter
    @Setter
    private String token;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
