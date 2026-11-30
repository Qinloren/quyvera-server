package com.zeeyeh.quyvera.plugin.sdk.event.permission;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.enums.PermissionType;
import lombok.Getter;
import lombok.Setter;

/**
 * 权限创建前事件
 * @author Qinloren
 * @date 2026/11/30 15:30
 */
public class PermissionCreatePreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 权限名称
     */
    @Getter
    @Setter
    private String permissionName;

    /**
     * 权限标识
     */
    @Getter
    @Setter
    private String permissionCode;

    /**
     * 权限类型:  0=菜单，1=按钮，2=API
     */
    @Getter
    @Setter
    private PermissionType permissionType;

    /**
     * 父权限ID，顶级为0
     */
    @Getter
    @Setter
    private Long parentId;

    /**
     * 权限描述
     */
    @Getter
    @Setter
    private String description;

    /**
     * 排序值
     */
    @Getter
    @Setter
    private Integer order;

    /**
     * 状态: 0=禁用，1=启用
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
