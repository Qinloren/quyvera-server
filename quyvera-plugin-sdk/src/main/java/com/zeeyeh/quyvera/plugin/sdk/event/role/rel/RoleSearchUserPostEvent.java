package com.zeeyeh.quyvera.plugin.sdk.event.role.rel;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 分页查询用户关联角色后事件
 * @author Qinloren
 * @date 2026/11/30 18:03
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleSearchUserPostEvent extends Event {

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 角色Id
     */
    private Long roleId;

    /**
     * 创建起始时间
     */
    private LocalDateTime createTimeStart;

    /**
     * 创建截止时间
     */
    private LocalDateTime createTimeEnd;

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
