package com.zeeyeh.quyvera.plugin.sdk.event.menu;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author Qinloren
 * @date 2026/11/30 19:59
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MenuSearchTreePostEvent extends Event {

    /**
     * 菜单Id
     */
    private Long id;

    /**
     * 父级菜单Id,顶级为0
     */
    private Long parentId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型: 0=目录，1=菜单
     */
    private Integer menuType;

    /**
     * 路由路径
     */
    private String routePath;

    /**
     * 前端组件路径
     */
    private String component;

    /**
     * 路由名称
     */
    private String routeName;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 排序值
     */
    private Integer order;

    /**
     * 是否显示：0=隐藏，1=显示
     */
    private Integer visible;

    /**
     * 状态：0=禁用，1=启用
     */
    private Integer status;

    /**
     * 是否缓存：0=否，1=是
     */
    private Integer keepAlive;

    /**
     * 重定向地址
     */
    private String redirect;

    /**
     * 权限Id
     */
    private Long permissionId;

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
