package com.zeeyeh.quyvera.auth.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.zeeyeh.quyvera.auth.enums.PermissionType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 权限视图对象
 * @author Qinloren
 * @date 2026/11/30 13:17
 */
@Data
@AllArgsConstructor
public class PermissionVo implements Serializable {

    @Serial
    @TableField(exist = false)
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
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 子权限列表
     */
    private List<PermissionVo> children;
}
