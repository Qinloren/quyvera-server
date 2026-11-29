package com.zeeyeh.quyvera.plugin.sdk.event.role;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色创建前事件
 * @author Qinloren
 * @date 2026/11/29 17:33
 */
public class RoleCreatePreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 角色编码
     */
    @Getter
    @Setter
    private String roleCode;

    /**
     * 角色名称
     */
    @Getter
    @Setter
    private String roleName;

    /**
     * 角色描述
     */
    @Getter
    @Setter
    private String description;

    /**
     * 排序
     */
    @Getter
    @Setter
    private Integer order;

    /**
     * 状态：0=启用、1=禁用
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
