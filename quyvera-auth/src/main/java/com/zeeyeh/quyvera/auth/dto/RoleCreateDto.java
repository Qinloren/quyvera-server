package com.zeeyeh.quyvera.auth.dto;

import com.zeeyeh.quyvera.auth.domain.Role;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 角色创建参数
 * @author Qinloren
 * @date 2026/11/29 16:10
 */
@Data
@AllArgsConstructor
@AutoMapper(target = Role.class)
public class RoleCreateDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer order;

    /**
     * 状态：0=启用、1=禁用
     */
    private Boolean status;
}
