package com.zeeyeh.quyvera.plugin.sdk.event.role;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色更新状态前事件
 * @author Qinloren
 * @date 2026/11/29 17:47
 */
public class RoleUpdateStatusPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 角色Id
     */
    @Getter
    @Setter
    private Long roleId;

    /**
     * 角色状态
     */
    @Getter
    @Setter
    private Boolean status;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
