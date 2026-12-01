package com.zeeyeh.quyvera.auth.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 菜单表
 */
@TableName(value ="qy_menu")
@Data
public class Menu implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 菜单Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 父级菜单Id,顶级为0
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 菜单名称
     */
    @TableField(value = "menu_name")
    private String menuName;

    /**
     * 菜单类型: 0=目录，1=菜单
     */
    @TableField(value = "menu_type")
    private Integer menuType;

    /**
     * 路由路径
     */
    @TableField(value = "route_path")
    private String routePath;

    /**
     * 前端组件路径
     */
    @TableField(value = "component")
    private String component;

    /**
     * 路由名称
     */
    @TableField(value = "route_name")
    private String routeName;

    /**
     * 菜单图标
     */
    @TableField(value = "icon")
    private String icon;

    /**
     * 排序值
     */
    @TableField(value = "order")
    private Integer order;

    /**
     * 是否显示：0=隐藏，1=显示
     */
    @TableField(value = "visible")
    private Integer visible;

    /**
     * 状态：0=禁用，1=启用
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 是否缓存：0=否，1=是
     */
    @TableField(value = "keep_alive")
    private Integer keepAlive;

    /**
     * 重定向地址
     */
    @TableField(value = "redirect")
    private String redirect;

    /**
     * 权限Id
     */
    @TableField(value = "permission_id")
    private Long permissionId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}