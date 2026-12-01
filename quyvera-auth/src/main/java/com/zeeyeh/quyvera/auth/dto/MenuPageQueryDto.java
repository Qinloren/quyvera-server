package com.zeeyeh.quyvera.auth.dto;

import com.zeeyeh.quyvera.auth.enums.MenuType;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 菜单分页查询请求参数
 * @author Qinloren
 * @date 2026/11/30 18:35
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class MenuPageQueryDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
    private MenuType menuType;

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
    private Boolean visible;

    /**
     * 状态：0=禁用，1=启用
     */
    private Boolean status;

    /**
     * 是否缓存：0=否，1=是
     */
    private Boolean keepAlive;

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
    @Builder.Default
    private String sort = "createTime";

    /**
     * 当前页码
     */
    @Builder.Default
    private Integer page = 1;

    /**
     * 每页大小
     */
    @Builder.Default
    private Integer size = 10;
}
