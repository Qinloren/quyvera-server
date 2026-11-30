package com.zeeyeh.quyvera.plugin.sdk.event.permission;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.enums.PermissionType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 权限树搜索前事件
 * @author Qinloren
 * @date 2026/11/30 15:33
 */
public class PermissionSearchTreePreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 权限Id
     */
    @Getter
    @Setter
    private Long id;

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

    /**
     * 创建时间
     */
    @Getter
    @Setter
    private LocalDateTime createTimeStart;

    /**
     * 创建时间
     */
    @Getter
    @Setter
    private LocalDateTime createTimeEnd;

    /**
     * 更新时间
     */
    @Getter
    @Setter
    private LocalDateTime updateTimeStart;

    /**
     * 更新时间
     */
    @Getter
    @Setter
    private LocalDateTime updateTimeEnd;

    /**
     * 排序字段
     */
    @Getter
    @Setter
    private String sort;

    /**
     * 当前页码
     */
    @Getter
    @Setter
    private Integer page;

    /**
     * 每页大小
     */
    @Getter
    @Setter
    private Integer size;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
