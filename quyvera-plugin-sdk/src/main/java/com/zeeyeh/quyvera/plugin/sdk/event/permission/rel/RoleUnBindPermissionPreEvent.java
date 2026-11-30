package com.zeeyeh.quyvera.plugin.sdk.event.permission.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.PermissionRef;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.RoleRef;
import lombok.Getter;
import lombok.Setter;

/**
 * 解绑角色权限前事件
 * @author Qinloren
 * @date 2026/11/30 17:13
 */
public class RoleUnBindPermissionPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 角色
     */
    @Getter
    @Setter
    private RoleRef role;

    /**
     * 权限
     */
    @Getter
    @Setter
    private PermissionRef permission;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
