package com.zeeyeh.quyvera.plugin.sdk.event.permission.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * 获取角色关联所有权限前事件
 * @author Qinloren
 * @date 2026/11/30 17:14
 */
public class RoleListPermissionPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 角色Id
     */
    @Getter
    @Setter
    private Long roleId;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}