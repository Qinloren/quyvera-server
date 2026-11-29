package com.zeeyeh.quyvera.plugin.sdk.event.role;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 角色搜索后事件
 * @author Qinloren
 * @date 2026/11/29 17:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleSearchPostEvent extends Event {

    /**
     * 角色Id
     */
    private Long id;

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer order;

    /**
     * 状态：0=启用、1=禁用
     */
    private Boolean status;

    /**
     * 创建起始时间
     */
    private LocalDateTime createTimeStart;

    /**
     * 创建截止时间
     */
    private LocalDateTime createTimeEnd;

    /**
     * 更新起始时间
     */
    private LocalDateTime updateTimeStart;

    /**
     * 更新截止时间
     */
    private LocalDateTime updateTimeEnd;

    /**
     * 排序字段
     */
    private String sort;

    /**
     * 当前页码
     */
    private Integer page;

    /**
     * 每页大小
     */
    private Integer size;
}
