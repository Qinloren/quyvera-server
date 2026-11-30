package com.zeeyeh.quyvera.plugin.sdk.event.role.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import com.zeeyeh.quyvera.plugin.sdk.model.domain.RoleRef;
import com.zeeyeh.quyvera.plugin.sdk.model.domain.UserRef;
import lombok.Getter;
import lombok.Setter;

/**
 * 解绑用户角色前事件
 * @author Qinloren
 * @date 2026/11/30 18:01
 */
public class RoleUnBindUserPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 用户
     */
    @Getter
    @Setter
    private UserRef user;

    /**
     * 角色
     */
    @Getter
    @Setter
    private RoleRef role;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
