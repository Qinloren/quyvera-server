package com.zeeyeh.quyvera.plugin.sdk.event.permission;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * 权限查询详情前事件
 * @author Qinloren
 * @date 2026/11/30 15:32
 */
public class PermissionFindDetailPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 查询 key
     */
    @Getter
    @Setter
    private String key;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
