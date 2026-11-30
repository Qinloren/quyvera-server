package com.zeeyeh.quyvera.auth.dto;

import com.zeeyeh.quyvera.auth.enums.PermissionType;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 权限更新请求参数
 * @author Qinloren
 * @date 2026/11/30 13:42
 */
@Data
@AllArgsConstructor
public class PermissionUpdateDto {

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
}
