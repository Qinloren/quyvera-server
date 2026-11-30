package com.zeeyeh.quyvera.auth.dto;

import com.zeeyeh.quyvera.auth.enums.PermissionType;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 权限分页查询请求参数
 * @author Qinloren
 * @date 2026/11/30 13:55
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class PermissionPageQueryDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
