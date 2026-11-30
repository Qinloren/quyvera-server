package com.zeeyeh.quyvera.plugin.sdk.event.permission;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Qinloren
 * @date 2026/11/30 15:32
 */
public class PermissionDeletePreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 权限Id
     */
    @Getter
    @Setter
    private Long permissionId;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
