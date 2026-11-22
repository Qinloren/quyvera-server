package com.zeeyeh.quyvera.plugin.sdk.event.auth;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 登录前事件
 * @author Qinloren
 * @date 2026/11/17 11:04
 */
public class AuthLoginPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 登录类型
     */
    @Getter
    @Setter
    private String type;

    /**
     * 登录参数
     */
    @Getter
    @Setter
    private Map<String, Object> params;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
