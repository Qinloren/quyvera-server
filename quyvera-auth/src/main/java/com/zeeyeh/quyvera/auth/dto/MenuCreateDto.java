package com.zeeyeh.quyvera.auth.dto;

import com.zeeyeh.quyvera.auth.domain.Menu;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 菜单创建请求参数
 * @author Qinloren
 * @date 2026/11/30 18:26
 */
@Data
@AllArgsConstructor
@AutoMapper(target = Menu.class)
public class MenuCreateDto {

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
}
