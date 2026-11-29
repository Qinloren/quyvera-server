package com.zeeyeh.quyvera.plugin.sdk.event.role;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 角色搜索前事件
 * @author Qinloren
 * @date 2026/11/29 17:43
 */
public class RoleSearchPreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 角色Id
     */
    @Getter
    @Setter
    private Long id;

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
     * 更新起始时间
     */
    @Getter
    @Setter
    private LocalDateTime updateTimeStart;

    /**
     * 更新截止时间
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
