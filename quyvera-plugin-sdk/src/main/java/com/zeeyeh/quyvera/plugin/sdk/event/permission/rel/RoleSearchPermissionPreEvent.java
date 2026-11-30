package com.zeeyeh.quyvera.plugin.sdk.event.permission.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 分页查询角色关联权限前事件
 * @author Qinloren
 * @date 2026/11/30 17:14
 */
public class RoleSearchPermissionPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 角色Id
     */
    @Getter
    @Setter
    private Long roleId;

    /**
     * 权限Id
     */
    @Getter
    @Setter
    private Long permissionId;

    /**
     * 创建起始时间
     */
    @Getter
    @Setter
    private LocalDateTime createTimeStart;

    /**
     * 创建截止时间
     */
    @Getter
    @Setter
    private LocalDateTime createTimeEnd;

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
