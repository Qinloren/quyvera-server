package com.zeeyeh.quyvera.plugin.sdk.event.permission;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.permission.enums.PermissionType;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 权限搜索后事件
 * @author Qinloren
 * @date 2026/11/30 15:33
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PermissionSearchPostEvent extends Event {

    /**
     * 权限Id
     */
    private Long id;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 权限标识
     */
    private String permissionCode;

    /**
     * 权限类型:  0=菜单，1=按钮，2=API
     */
    private PermissionType permissionType;

    /**
     * 父权限ID，顶级为0
     */
    private Long parentId;

    /**
     * 权限描述
     */
    private String description;

    /**
     * 排序值
     */
    private Integer order;

    /**
     * 状态: 0=禁用，1=启用
     */
    private Boolean status;

    /**
     * 创建时间
     */
    private LocalDateTime createTimeStart;

    /**
     * 创建时间
     */
    private LocalDateTime createTimeEnd;

    /**
     * 更新时间
     */
    private LocalDateTime updateTimeStart;

    /**
     * 更新时间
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
