package com.zeeyeh.quyvera.plugin.sdk.event.role;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * 查询角色详情前事件
 * @author Qinloren
 * @date 2026/11/29 17:38
 */
public class RoleFindDetailPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 查询类型
     */
    @Getter
    @Setter
    private String type;

    /**
     * 查询值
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
