package com.zeeyeh.quyvera.plugin.sdk.event.menu;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Qinloren
 * @date 2026/11/30 19:48
 */
public class MenuUpdatePreEvent extends Event implements Vetoable {
    private boolean vetoed;

    /**
     * 菜单Id
     */
    @Getter
    @Setter
    private Long menuId;

    /**
     * 父级菜单Id,顶级为0
     */
    @Getter
    @Setter
    private Long parentId;

    /**
     * 菜单名称
     */
    @Getter
    @Setter
    private String menuName;

    /**
     * 菜单类型: 0=目录，1=菜单
     */
    @Getter
    @Setter
    private Integer menuType;

    /**
     * 路由路径
     */
    @Getter
    @Setter
    private String routePath;

    /**
     * 前端组件路径
     */
    @Getter
    @Setter
    private String component;

    /**
     * 路由名称
     */
    @Getter
    @Setter
    private String routeName;

    /**
     * 菜单图标
     */
    @Getter
    @Setter
    private String icon;

    /**
     * 排序值
     */
    @Getter
    @Setter
    private Integer order;

    /**
     * 是否显示：0=隐藏，1=显示
     */
    @Getter
    @Setter
    private Integer visible;

    /**
     * 状态：0=禁用，1=启用
     */
    @Getter
    @Setter
    private Integer status;

    /**
     * 是否缓存：0=否，1=是
     */
    @Getter
    @Setter
    private Integer keepAlive;

    /**
     * 重定向地址
     */
    @Getter
    @Setter
    private String redirect;

    /**
     * 权限Id
     */
    @Getter
    @Setter
    private Long permissionId;

    @Override
    public boolean isVetoed() {
        return vetoed;
    }

    @Override
    public void setVetoed(boolean vetoed) {
        this.vetoed = vetoed;
    }
}
