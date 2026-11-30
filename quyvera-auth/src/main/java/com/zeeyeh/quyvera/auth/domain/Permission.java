package com.zeeyeh.quyvera.auth.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.auth.enums.PermissionType;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 权限表
 */
@TableName(value ="qy_permission")
@Data
public class Permission implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 权限Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 权限名称
     */
    @TableField(value = "permission_name")
    private String permissionName;

    /**
     * 权限标识
     */
    @TableField(value = "permission_code")
    private String permissionCode;

    /**
     * 权限类型:  0=菜单，1=按钮，2=API
     */
    @TableField(value = "permission_type")
    private PermissionType permissionType;

    /**
     * 父权限ID，顶级为0
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 权限描述
     */
    @TableField(value = "description")
    private String description;

    /**
     * 排序值
     */
    @TableField(value = "order")
    private Integer order;

    /**
     * 状态: 0=禁用，1=启用
     */
    @TableField(value = "status")
    private Boolean status;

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